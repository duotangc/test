package studio;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.*;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.*;

@RestController
@EnableScheduling
public class Registry {
    private final String base = System.getenv("NACOS_URL")+"/nacos/v3/client/ns/";
    public final String revision = System.getenv("REVISION");
    private final String group = "rt"+revision.substring(0,12);
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    @Value("${spring.application.name}") String service;
    @Value("${server.port:8080}") int port;
    private String ip() throws Exception {
        String v=System.getenv("SERVICE_IP");
        return v==null ? InetAddress.getLocalHost().getHostAddress() : v;
    }
    JsonNode request(String url,boolean post) throws Exception {
        HttpRequest.Builder b=HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(3));
        if(post)b.POST(HttpRequest.BodyPublishers.noBody());
        HttpResponse<String> r=http.send(b.build(),HttpResponse.BodyHandlers.ofString());
        if(r.statusCode()!=200) throw new IllegalStateException("upstream HTTP "+r.statusCode());
        return mapper.readTree(r.body());
    }
    private String filter(String name){return "groupName="+group+"&serviceName="+name;}
    @Scheduled(fixedDelay=5000)
    public void register(){
        try{
            JsonNode r=request(base+"instance?"+filter(service)+"&ip="+ip()+"&port="+port+"&ephemeral=true",true);
            if(r.path("code").asInt(-1)!=0)throw new IllegalStateException("registration");
        }catch(Exception e){System.err.println("WARN registry "+service+" "+e.getClass().getSimpleName());}
    }
    private String discover(String name) throws Exception {
        JsonNode rows=request(base+"instance/list?"+filter(name),false).path("data");
        String prefix="PEER_"+name.toUpperCase(Locale.ROOT);
        String host=service.equals(name)?ip():Objects.requireNonNull(System.getenv(prefix));
        String addr=InetAddress.getByName(host).getHostAddress();
        int expected=service.equals(name)?port:Integer.parseInt(System.getenv().getOrDefault(prefix+"_PORT","8080"));
        for(JsonNode item:rows){
            if(item.path("healthy").asBoolean() && item.path("enabled").asBoolean(true)
                && item.path("ip").asText().equals(addr)&&item.path("port").asInt()==expected)
                return "http://"+addr+":"+expected;
        }
        throw new IllegalStateException(name+" unavailable");
    }
    public JsonNode call(String name,String path) throws Exception {
        JsonNode result=request(discover(name)+path,false);
        if(!revision.equals(result.path("revision").asText()))throw new IllegalStateException("mixed releases");
        return result;
    }
    @GetMapping("/internal/ready")
    public Map<String,Object> ready() throws Exception {
        discover(service);
        return Map.of("ok",true,"service",service,"revision",revision,"registered",true);
    }
}

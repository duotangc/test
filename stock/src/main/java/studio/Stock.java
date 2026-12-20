package studio;
import java.util.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.*;
import org.springframework.data.redis.core.StringRedisTemplate;
@SpringBootApplication
@RestController
public class Stock {
    public static void main(String[] args){SpringApplication.run(Stock.class,args);}
    private final Registry registry;
    private final StringRedisTemplate redis;
    Stock(Registry r,StringRedisTemplate redis){this.registry=r;this.redis=redis;}
    @GetMapping("/internal/stock")
    public Map<String,Object> current() throws Exception {
        JsonNode records=registry.call("catalog","/internal/catalog").get("items");
        int total=0;
        for(JsonNode b:records)total+=b.get("available").asInt();
        String prefix="stock:"+registry.revision;
        redis.opsForValue().set(prefix,Integer.toString(total),java.time.Duration.ofMinutes(5));
        int cached=Integer.parseInt(Objects.requireNonNull(redis.opsForValue().get(prefix)));
        if(total!=cached)throw new IllegalStateException("stock mismatch");
        return Map.of("revision",registry.revision,"count",cached,"cache",true);
    }
}

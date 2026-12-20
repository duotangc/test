package studio;
import java.util.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.*;
@SpringBootApplication
@RestController
public class Gateway {
    public static void main(String[] args){SpringApplication.run(Gateway.class,args);}
    private final Registry registry;
    Gateway(Registry r){this.registry=r;}
    @GetMapping("/api/library")
    public Map<String,Object> library() throws Exception {
        JsonNode books=registry.call("catalog","/internal/catalog").get("items");
        JsonNode stock=registry.call("stock","/internal/stock");
        return Map.of("revision",registry.revision,"items",books,"count",stock.get("count"),"cache",stock.get("cache"));
    }
}

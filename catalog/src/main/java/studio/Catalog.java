package studio;
import java.util.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.*;
import org.springframework.jdbc.core.JdbcTemplate;
@SpringBootApplication
@RestController
public class Catalog {
    public static void main(String[] args){SpringApplication.run(Catalog.class,args);}
    private final Registry registry;
    private final JdbcTemplate db;
    Catalog(Registry r,JdbcTemplate db){this.registry=r;this.db=db;}
    @GetMapping("/internal/catalog")
    public Map<String,Object> list(){
        return Map.of("revision",registry.revision,"items",db.queryForList("SELECT b.id,b.title,b.available,s.label AS shelf FROM books b JOIN shelves s ON s.id=b.shelf ORDER BY b.id"));
    }
}

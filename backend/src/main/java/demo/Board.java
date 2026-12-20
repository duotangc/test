package demo;
import java.util.*;
import java.nio.file.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@SpringBootApplication
public class Board {
    public static void main(String[] args) { SpringApplication.run(Board.class,args); }
    private final JdbcTemplate sql;
    private final String version=System.getenv("REVISION");
    private final String key;
    public Board(JdbcTemplate db) throws Exception {
        sql=db;
        key=Files.readString(Path.of(System.getenv("KEY_FILE"))).strip();
        if(key.length()<32)throw new IllegalArgumentException("operator key unavailable");
    }
    @GetMapping("/api/health")
    public Map<String,Object> health() {
        int rows=sql.queryForObject("SELECT COUNT(*) FROM cards c JOIN lanes l ON l.id=c.lane_id",Integer.class);
        int checks=sql.queryForObject("SELECT COUNT(*) FROM receipts",Integer.class);
        return Map.of("ok",rows>0,"revision",version,"rows",rows,"checks",checks);
    }
    @GetMapping("/api/cards")
    public Map<String,Object> cards() {
        var items=sql.queryForList("SELECT c.id,l.label AS lane,c.title,c.done FROM cards c JOIN lanes l ON c.lane_id=l.id ORDER BY c.id");
        return Map.of("items",items,"revision",version);
    }
    private void allowed(String token) {
        if(!key.equals(token))throw new ResponseStatusException(HttpStatus.FORBIDDEN);
    }
    @PostMapping("/api/cards/{id}/toggle")
    public Map<String,Object> toggle(@PathVariable long id,@RequestHeader(value="X-Operator",defaultValue="") String token){
        allowed(token);
        if(sql.update("UPDATE cards SET done=NOT done WHERE id=?",id)!=1)throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return cards();
    }
    @PostMapping("/api/probe/{code}")
    public Map<String,Object> receipt(@PathVariable String code,@RequestHeader(value="X-Operator",defaultValue="") String token){
        allowed(token);
        if(!code.matches("[0-9a-f]{24}"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        sql.update("INSERT IGNORE INTO receipts(code) VALUES(?)",code);
        return Map.of("written",sql.queryForObject("SELECT COUNT(*) FROM receipts WHERE code=?",Integer.class,code));
    }
}

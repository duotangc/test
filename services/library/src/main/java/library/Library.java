package library;

import java.util.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class Library {
    public static void main(String[] args) { SpringApplication.run(Library.class, args); }
    private final JdbcTemplate db;
    public Library(JdbcTemplate db) { this.db = db; }

    @GetMapping("/api/books")
    public List<Map<String,Object>> books() {
        return db.queryForList("SELECT b.id,b.title,s.label AS shelf FROM books b JOIN shelves s ON b.shelf=s.id ORDER BY b.id");
    }
}

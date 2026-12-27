package ma.uca.benchmark.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="category")
public class Category {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false, unique=true, length=32) public String code;
    @Column(nullable=false, length=128) public String name;
    @Column(name="updated_at", nullable=false) public Instant updatedAt = Instant.now();
    @JsonIgnore @OneToMany(mappedBy="category", fetch=FetchType.LAZY) public List<Item> items = new ArrayList<>();
    protected Category() {}
    public Category(String code, String name) { this.code=code; this.name=name; }
}

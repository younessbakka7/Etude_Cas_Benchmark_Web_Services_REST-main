package ma.uca.benchmark.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity @Table(name="item", indexes={@Index(name="idx_item_category", columnList="category_id"), @Index(name="idx_item_updated_at", columnList="updated_at")})
public class Item {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false, unique=true, length=64) public String sku;
    @Column(nullable=false, length=128) public String name;
    @Column(nullable=false, precision=10, scale=2) public BigDecimal price;
    @Column(nullable=false) public int stock;
    @ManyToOne(optional=false) @JoinColumn(name="category_id") public Category category;
    @Column(name="updated_at", nullable=false) public Instant updatedAt = Instant.now();
    protected Item() {}
    public Item(String sku, String name, BigDecimal price, int stock, Category category) { this.sku=sku; this.name=name; this.price=price; this.stock=stock; this.category=category; }
}

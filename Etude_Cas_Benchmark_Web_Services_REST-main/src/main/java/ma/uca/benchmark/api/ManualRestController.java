package ma.uca.benchmark.api;

import ma.uca.benchmark.domain.*;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @Profile("manual")
public class ManualRestController {
    private final CatalogService s;
    public ManualRestController(CatalogService s) { this.s=s; }
    @GetMapping("/categories") public Page<Category> categories(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) { return s.categories(page,size); }
    @GetMapping("/categories/{id}") public Category category(@PathVariable long id) { return s.category(id); }
    @PostMapping("/categories") public Category createCategory(@RequestBody Category c) { return s.save(c); }
    @PutMapping("/categories/{id}") public Category updateCategory(@PathVariable long id,@RequestBody Category c) { var x=s.category(id); x.code=c.code; x.name=c.name; return s.save(x); }
    @DeleteMapping("/categories/{id}") public void deleteCategory(@PathVariable long id) { s.deleteCategory(id); }
    @GetMapping("/items") public Page<Item> items(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size,@RequestParam(required=false) Long categoryId) { return s.items(page,size,categoryId); }
    @GetMapping("/items/{id}") public Item item(@PathVariable long id) { return s.item(id); }
    @PostMapping("/items") public Item createItem(@RequestBody ItemInput v) { return s.save(v.toItem(s)); }
    @PutMapping("/items/{id}") public Item updateItem(@PathVariable long id,@RequestBody ItemInput v) { var i=s.item(id); v.apply(i,s); return s.save(i); }
    @DeleteMapping("/items/{id}") public void deleteItem(@PathVariable long id) { s.deleteItem(id); }
    @GetMapping("/categories/{id}/items") public List<Item> categoryItems(@PathVariable long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="50") int size) { return s.categoryItems(id,page,size); }
    public record ItemInput(String sku,String name,java.math.BigDecimal price,int stock,long categoryId) {
        Item toItem(CatalogService s) { return new Item(sku,name,price,stock,s.category(categoryId)); }
        void apply(Item i,CatalogService s) { i.sku=sku;i.name=name;i.price=price;i.stock=stock;i.category=s.category(categoryId); }
    }
}

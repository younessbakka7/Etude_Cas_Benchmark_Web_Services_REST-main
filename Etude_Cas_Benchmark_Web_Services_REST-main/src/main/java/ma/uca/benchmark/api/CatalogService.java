package ma.uca.benchmark.api;

import ma.uca.benchmark.domain.*;
import ma.uca.benchmark.repo.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CatalogService {
    private final CategoryRepository categories; private final ItemRepository items;
    public CatalogService(CategoryRepository c, ItemRepository i) { categories=c; items=i; }
    public Page<Category> categories(int page,int size) { return categories.findAll(PageRequest.of(Math.max(0,page),Math.clamp(size,1,200),Sort.by("id"))); }
    public Category category(long id) { return categories.findById(id).orElseThrow(); }
    public Category save(Category c) { return categories.save(c); }
    public void deleteCategory(long id) { categories.deleteById(id); }
    public Page<Item> items(int page,int size,Long categoryId) { var p=PageRequest.of(Math.max(0,page),Math.clamp(size,1,200),Sort.by("id")); return categoryId==null?items.findAll(p):items.findByCategoryId(categoryId,p); }
    public Item item(long id) { return items.findById(id).orElseThrow(); }
    public Item save(Item i) { return items.save(i); }
    public void deleteItem(long id) { items.deleteById(id); }
    public List<Item> categoryItems(long id,int page,int size) { return items.findByCategoryId(id,PageRequest.of(Math.max(0,page),Math.clamp(size,1,200),Sort.by("id"))).getContent(); }
}

package ma.uca.benchmark.api;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import ma.uca.benchmark.domain.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.List;

@Component @Profile("jersey") @Path("/") @Produces(MediaType.APPLICATION_JSON) @Consumes(MediaType.APPLICATION_JSON)
public class CategoryItemsRestResource {
    private final CatalogService s;
    public CategoryItemsRestResource(CatalogService s) { this.s=s; }
    @GET @Path("categories") public Object categories(@QueryParam("page") @DefaultValue("0") int page,@QueryParam("size") @DefaultValue("50") int size) { return s.categories(page,size); }
    @GET @Path("categories/{id}") public Category category(@PathParam("id") long id) { return s.category(id); }
    @POST @Path("categories") public Category createCategory(Category c) { return s.save(c); }
    @PUT @Path("categories/{id}") public Category updateCategory(@PathParam("id") long id,Category c) { var old=s.category(id); old.code=c.code;old.name=c.name;return s.save(old); }
    @DELETE @Path("categories/{id}") public void deleteCategory(@PathParam("id") long id) { s.deleteCategory(id); }
    @GET @Path("items") public Object items(@QueryParam("page") @DefaultValue("0") int page,@QueryParam("size") @DefaultValue("50") int size,@QueryParam("categoryId") Long categoryId) { return s.items(page,size,categoryId); }
    @GET @Path("items/{id}") public Item item(@PathParam("id") long id) { return s.item(id); }
    @POST @Path("items") public Item createItem(ManualRestController.ItemInput i) { return s.save(i.toItem(s)); }
    @PUT @Path("items/{id}") public Item updateItem(@PathParam("id") long id,ManualRestController.ItemInput v) { var i=s.item(id);v.apply(i,s);return s.save(i); }
    @DELETE @Path("items/{id}") public void deleteItem(@PathParam("id") long id) { s.deleteItem(id); }
    @GET @Path("categories/{id}/items") public List<Item> relation(@PathParam("id") long id,@QueryParam("page") @DefaultValue("0") int page,@QueryParam("size") @DefaultValue("50") int size) { return s.categoryItems(id,page,size); }
}

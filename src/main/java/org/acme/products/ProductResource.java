package org.acme.products;

import io.smallrye.common.annotation.Blocking;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.jnosql.mapping.Database;
import org.eclipse.jnosql.mapping.DatabaseType;

import java.util.List;

@Path("/products")
@ApplicationScoped
@Blocking
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    private final Products products;

    @Inject
    public ProductResource(@Database(DatabaseType.DOCUMENT) Products products) {
        this.products = products;
    }

    @POST
    public Response save(Product product) {
        return Response.status(Response.Status.CREATED)
                .entity(products.save(product))
                .build();
    }

    @GET
    @Path("/{id}")
    public Response find(@PathParam("id") String id) {
        return products.findById(id)
                .map(product -> Response.ok(product).build())
                .orElseGet(() -> Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    public List<Product> findAll() {
        return products.findAll().toList();
    }

    @GET
    @Path("/search")
    public List<Product> search(@QueryParam("name") String name) {
        return products.findByName(name);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") String id) {
        products.deleteById(id);
        return Response.noContent().build();
    }
}

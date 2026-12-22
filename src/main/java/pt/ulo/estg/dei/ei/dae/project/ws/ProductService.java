package pt.ulo.estg.dei.ei.dae.project.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import pt.ulo.estg.dei.ei.dae.project.dtos.ProductDTO;
import pt.ulo.estg.dei.ei.dae.project.ejbs.ProductBean;
import pt.ulo.estg.dei.ei.dae.project.entities.Product;
import pt.ulo.estg.dei.ei.dae.project.exceptions.MyEntityNotFoundException;
import pt.ulo.estg.dei.ei.dae.project.security.Authenticated;

import java.util.List;

@Path("products") // This service lives at: /api/products/...
@Produces({MediaType.APPLICATION_JSON})
@Consumes({MediaType.APPLICATION_JSON})
@Authenticated
@RolesAllowed({"Manager"})
public class ProductService {

    @EJB
    private ProductBean productBean;

    @GET
    @Path("/")
    public List<ProductDTO> getAll() {
        List<Product> products = productBean.findAll();
        return ProductDTO.from(products);
    }

    @GET
    @Path("{id}")
    @RolesAllowed({"Manager","Client"})
    public Response get(@PathParam("id") int id) throws MyEntityNotFoundException {
        var product = productBean.find(id);
        if (product == null) {
            throw new MyEntityNotFoundException("Product " + id + " not found.");
        }
        return Response.status(Response.Status.OK)
                .entity(ProductDTO.from(product))
                .build();
    }
}

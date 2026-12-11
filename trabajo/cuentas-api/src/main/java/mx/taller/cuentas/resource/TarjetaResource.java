package mx.taller.cuentas.resource;

import java.net.URI;
import java.util.List;

import org.springframework.stereotype.Component;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import mx.taller.cuentas.dto.TarjetaRequestDto;
import mx.taller.cuentas.model.Tarjeta;
import mx.taller.cuentas.service.TarjetaService;

@Component
@Path("/tarjetas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TarjetaResource {

    private final TarjetaService tarjetaService;

    public TarjetaResource(TarjetaService tarjetaService) {
        this.tarjetaService = tarjetaService;
    }

    @GET
    public List<Tarjeta> listar() {
        return tarjetaService.listar();
    }

    @GET
    @Path("/{id}")
    public Tarjeta buscarPorId(@PathParam("id") Long id) {
        return tarjetaService.buscarPorId(id);
    }

    @POST
    public Response crear(TarjetaRequestDto request) {
        Tarjeta tarjeta = tarjetaService.crear(
                request.getNumero(), request.getTipo(), request.getLimite());
        URI uri = URI.create("/tarjetas/" + tarjeta.getId());
        return Response.created(uri).entity(tarjeta).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, TarjetaRequestDto request) {
        Tarjeta tarjeta = tarjetaService.actualizar(id, request.getTipo(), request.getLimite());
        return Response.ok(tarjeta).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        tarjetaService.eliminar(id);
        return Response.noContent().build();
    }
}
package mx.taller.cuentas.resource;

import jakarta.ws.rs.PathParam;
import java.util.List;
import java.net.URI;

import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import mx.taller.cuentas.dto.CuentaRequestDto;
import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.service.CuentaService;


@Component
@Path("/cuentas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CuentaResource {
//aqui ya tengo mi constructor para inyectar la dependencia de CuentaService/inyeccion de spring
    private final CuentaService cuentaService;
    public CuentaResource(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @GET
    public List<Cuenta> listar() {
        return cuentaService.listar();
    }

    @GET
    @Path("/{id}")
    public Cuenta consultar(@PathParam("id") Long id) {
        return cuentaService.consultar(id);
    }

    @POST
    public Response abrir(CuentaRequestDto request) {
        Cuenta cuenta = cuentaService.abrir(request.getTitular(), request.getSaldoInicial());
        URI uri = URI.create("/cuentas/" + cuenta.getId());
        return Response.created(uri).entity(cuenta).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizarTitular(@PathParam("id") Long id, CuentaRequestDto request) {
        Cuenta cuenta = cuentaService.actualizarTitular(id, request.getTitular());
        return Response.ok(cuenta).build();
    }

    @DELETE
    @Path("/{id}")
    public Response cerrar(@PathParam("id") Long id) {
        cuentaService.cerrar(id);
        return Response.noContent().build();
    }
}

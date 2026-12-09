package mx.taller.cuentas.resource;

import jakarta.ws.rs.PathParam;
import java.util.List;

import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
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
}

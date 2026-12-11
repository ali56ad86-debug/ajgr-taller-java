package mx.taller.cuentas.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.core.Response;
import mx.taller.cuentas.dto.TarjetaRequestDto;
import mx.taller.cuentas.enums.TipoTarjeta;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.model.Tarjeta;
import mx.taller.cuentas.service.TarjetaService;

@ExtendWith(MockitoExtension.class)
class TarjetaResourceTest {

    @Mock
    private TarjetaService tarjetaService;

    @InjectMocks
    private TarjetaResource tarjetaResource;

    private static Tarjeta tarjeta(Long id, String numero, TipoTarjeta tipo, String limite) {
        Tarjeta tarjeta = new Tarjeta(numero, tipo, new BigDecimal(limite));
        tarjeta.setId(id);
        return tarjeta;
    }

    @Test
    void listarDevuelveListaDelServicio() {
        List<Tarjeta> tarjetas = List.of(
                tarjeta(1L, "4000123412341234", TipoTarjeta.CREDITO, "2500.00"));
        when(tarjetaService.listar()).thenReturn(tarjetas);

        assertSame(tarjetas, tarjetaResource.listar());
    }

    @Test
    void buscarPorIdDevuelveTarjetaDelServicio() {
        Tarjeta tarjeta = tarjeta(1L, "4000123412341234", TipoTarjeta.CREDITO, "2500.00");
        when(tarjetaService.buscarPorId(1L)).thenReturn(tarjeta);

        assertSame(tarjeta, tarjetaResource.buscarPorId(1L));
    }

    @Test
    void crearResponde201ConLocation() {
        TarjetaRequestDto request = new TarjetaRequestDto();
        request.setNumero("4000123412341234");
        request.setTipo(TipoTarjeta.CREDITO);
        request.setLimite(new BigDecimal("2500.00"));
        Tarjeta guardada = tarjeta(1L, request.getNumero(), request.getTipo(), "2500.00");
        when(tarjetaService.crear(request.getNumero(), request.getTipo(), request.getLimite()))
                .thenReturn(guardada);

        Response response = tarjetaResource.crear(request);

        assertEquals(201, response.getStatus());
        assertEquals(URI.create("/tarjetas/1"), response.getLocation());
        assertSame(guardada, response.getEntity());
    }

    @Test
    void crearConLimiteInvalidoPropagaExcepcion() {
        TarjetaRequestDto request = new TarjetaRequestDto();
        request.setNumero("4000123412341234");
        request.setTipo(TipoTarjeta.CREDITO);
        request.setLimite(BigDecimal.ZERO);
        when(tarjetaService.crear(request.getNumero(), request.getTipo(), request.getLimite()))
                .thenThrow(new DatoInvalidoException("El límite debe ser mayor que cero"));

        assertThrows(DatoInvalidoException.class, () -> tarjetaResource.crear(request));
    }

    @Test
    void actualizarResponde200SinCambiarNumero() {
        TarjetaRequestDto request = new TarjetaRequestDto();
        request.setNumero("9999999999999999");
        request.setTipo(TipoTarjeta.DEBITO);
        request.setLimite(new BigDecimal("500.00"));
        Tarjeta actualizada = tarjeta(1L, "4000123412341234", TipoTarjeta.DEBITO, "500.00");
        when(tarjetaService.actualizar(1L, TipoTarjeta.DEBITO, new BigDecimal("500.00")))
                .thenReturn(actualizada);

        Response response = tarjetaResource.actualizar(1L, request);

        assertEquals(200, response.getStatus());
        assertSame(actualizada, response.getEntity());
        verify(tarjetaService).actualizar(1L, TipoTarjeta.DEBITO, new BigDecimal("500.00"));
    }

    @Test
    void eliminarResponde204() {
        Response response = tarjetaResource.eliminar(1L);

        assertEquals(204, response.getStatus());
        verify(tarjetaService).eliminar(1L);
    }
}
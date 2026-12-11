package mx.taller.cuentas.service.impl;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas.enums.TipoTarjeta;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.TarjetaNoEncontradaException;
import mx.taller.cuentas.model.Tarjeta;
import mx.taller.cuentas.repository.TarjetaRepository;

@ExtendWith(MockitoExtension.class)
class TarjetaServiceImplTest {

    @Mock
    private TarjetaRepository tarjetaRepository;

    @InjectMocks
    private TarjetaServiceImpl tarjetaService;

    @Test
    void crearTarjetaValidaYGuardarTest() {
        when(tarjetaRepository.save(any(Tarjeta.class))).thenAnswer(invocation -> {
            Tarjeta tarjeta = invocation.getArgument(0);
            tarjeta.setId(1L);
            return tarjeta;
        });

        Tarjeta tarjeta = tarjetaService.crear(
                "4000123412341234", TipoTarjeta.CREDITO, new BigDecimal("2500.00"));

        assertAll(
                () -> assertEquals(1L, tarjeta.getId()),
                () -> assertEquals("4000123412341234", tarjeta.getNumero()),
                () -> assertEquals(TipoTarjeta.CREDITO, tarjeta.getTipo()),
                () -> assertEquals(new BigDecimal("2500.00"), tarjeta.getLimite()));
        verify(tarjetaRepository).save(any(Tarjeta.class));
    }

    @Test
    void crearTarjetaConLimiteCeroLanzaExcepcionYSinGuardarTest() {
        assertThrows(DatoInvalidoException.class, () -> tarjetaService.crear(
                "4000123412341234", TipoTarjeta.CREDITO, BigDecimal.ZERO));

        verify(tarjetaRepository, never()).save(any(Tarjeta.class));
    }

    @Test
    void buscarTarjetaExistenteTest() {
        Tarjeta tarjeta = new Tarjeta(
                "4000123412341234", TipoTarjeta.CREDITO, new BigDecimal("2500.00"));
        tarjeta.setId(1L);
        when(tarjetaRepository.findById(1L)).thenReturn(Optional.of(tarjeta));

        Tarjeta resultado = tarjetaService.buscarPorId(1L);

        assertSame(tarjeta, resultado);
        verify(tarjetaRepository).findById(1L);
    }

    @Test
    void buscarTarjetaInexistenteLanzaExcepcionTest() {
        when(tarjetaRepository.findById(99L)).thenReturn(Optional.empty());

        TarjetaNoEncontradaException excepcion = assertThrows(
                TarjetaNoEncontradaException.class, () -> tarjetaService.buscarPorId(99L));

        assertEquals("No existe la tarjeta con id 99", excepcion.getMessage());
        verify(tarjetaRepository).findById(99L);
    }

    @Test
    void listarTarjetasDevuelveTarjetasDelRepositorioTest() {
        Tarjeta tarjeta = new Tarjeta(
                "4000123412341234", TipoTarjeta.CREDITO, new BigDecimal("2500.00"));
        List<Tarjeta> tarjetas = List.of(tarjeta);
        when(tarjetaRepository.findAll()).thenReturn(tarjetas);

        List<Tarjeta> resultado = tarjetaService.listar();

        assertSame(tarjetas, resultado);
        verify(tarjetaRepository).findAll();
    }

        @Test
        void actualizarTarjetaExistenteActualizaTipoYLimiteSinCambiarNumeroTest() {
        Tarjeta tarjeta = new Tarjeta(
            "4000123412341234", TipoTarjeta.CREDITO, new BigDecimal("2500.00"));
        tarjeta.setId(1L);
        when(tarjetaRepository.findById(1L)).thenReturn(Optional.of(tarjeta));
        when(tarjetaRepository.save(any(Tarjeta.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        Tarjeta resultado = tarjetaService.actualizar(
            1L, TipoTarjeta.DEBITO, new BigDecimal("500.00"));

        assertAll(
            () -> assertSame(tarjeta, resultado),
            () -> assertEquals("4000123412341234", resultado.getNumero()),
            () -> assertEquals(TipoTarjeta.DEBITO, resultado.getTipo()),
            () -> assertEquals(new BigDecimal("500.00"), resultado.getLimite()));
        verify(tarjetaRepository).save(tarjeta);
        }

        @Test
        void actualizarTarjetaConLimiteCeroLanzaExcepcionYSinGuardarTest() {
        assertThrows(DatoInvalidoException.class,
            () -> tarjetaService.actualizar(1L, TipoTarjeta.DEBITO, BigDecimal.ZERO));

        verify(tarjetaRepository, never()).save(any(Tarjeta.class));
        }

        @Test
        void actualizarTarjetaInexistenteLanzaExcepcionTest() {
        when(tarjetaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TarjetaNoEncontradaException.class,
            () -> tarjetaService.actualizar(99L, TipoTarjeta.DEBITO, new BigDecimal("500.00")));

        verify(tarjetaRepository, never()).save(any(Tarjeta.class));
        }

        @Test
        void eliminarTarjetaExistenteLaEliminaTest() {
            Tarjeta tarjeta = new Tarjeta(
                    "4000123412341234", TipoTarjeta.CREDITO, new BigDecimal("2500.00"));
            tarjeta.setId(1L);
            when(tarjetaRepository.findById(1L)).thenReturn(Optional.of(tarjeta));

            tarjetaService.eliminar(1L);

            verify(tarjetaRepository).deleteById(1L);
        }

        @Test
        void eliminarTarjetaInexistenteNoLaEliminaTest() {
            when(tarjetaRepository.findById(99L)).thenReturn(Optional.empty());

            assertThrows(TarjetaNoEncontradaException.class, () -> tarjetaService.eliminar(99L));

            verify(tarjetaRepository, never()).deleteById(99L);
        }
}
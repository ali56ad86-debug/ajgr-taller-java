package mx.taller.cuentas.service.impl;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.exception.CuentaConSaldoException;
import mx.taller.cuentas.exception.CuentaNoEncontradaException;
import mx.taller.cuentas.repository.CuentaRepository;
import mx.taller.cuentas.service.NumeroCuentaService;

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private NumeroCuentaService numeroCuentaService;

    @InjectMocks
    private CuentaServiceImpl cuentaService;

    @Test
    @DisplayName("P1. Abrir y guardar la cuenta")
    void abrirCuentaYGuardarTest() {
        when(numeroCuentaService.siguiente()).thenReturn("1000000000");
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(invocation -> {
            Cuenta cuenta = invocation.getArgument(0);
            cuenta.setId(1L);
            return cuenta;
        });

        Cuenta cuenta = cuentaService.abrir("Ana López", new BigDecimal("100.00"));

        assertAll(
                () -> assertEquals(1L, cuenta.getId()),
                () -> assertEquals("1000000000", cuenta.getNumero()),
                () -> assertEquals("Ana López", cuenta.getTitular()));

        verify(numeroCuentaService, times(1)).siguiente();
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P2. Consultar una cuenta existente")
    void consultarCuentaExistenteTest() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        Cuenta resultado = cuentaService.consultar(1L);

        assertSame(cuenta, resultado);
        verify(cuentaRepository).findById(1L);
    }

    @Test
    @DisplayName("P3 (R5). Consultar cuenta inexistente")
    void consultarCuentaInexistenteLanzaCuentaNoEncontradaExceptionTest() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        CuentaNoEncontradaException excepcion = assertThrows(
                CuentaNoEncontradaException.class,
                () -> cuentaService.consultar(99L));

        assertEquals("No existe la cuenta con id 99", excepcion.getMessage());
        verify(cuentaRepository).findById(99L);
    }

    @Test
    @DisplayName("P4. Listar cuentas")
    void listarDevuelveCuentasDelRepositorioTest() {
        Cuenta cuenta1 = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        Cuenta cuenta2 = new Cuenta("1000000001", "Luis Pérez", new BigDecimal("200.00"));
        List<Cuenta> cuentas = List.of(cuenta1, cuenta2);
        when(cuentaRepository.findAll()).thenReturn(cuentas);

        List<Cuenta> resultado = cuentaService.listar();

        assertEquals(cuentas, resultado);
        verify(cuentaRepository).findAll();
    }

    @Test
    @DisplayName("P5 (R5). Actualizar titular de cuenta inexistente")
    void actualizarTitularCuentaInexistenteNoGuardaTest() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class,
                () -> cuentaService.actualizarTitular(99L, "Ana María López"));

        verify(cuentaRepository).findById(99L);
        verify(cuentaRepository, never()).save(any(Cuenta.class));
    }

    @Test
    @DisplayName("P6. Actualizar titular de cuenta existente")
    void actualizarTitularCuentaExistenteGuardaCambiosTest() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("100.00"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cuenta resultado = cuentaService.actualizarTitular(1L, "Ana María López");

        assertAll(
                () -> assertEquals("Ana María López", resultado.getTitular()),
                () -> assertEquals(1L, resultado.getId()));
        verify(cuentaRepository).save(cuenta);
    }

    @Test
    @DisplayName("P7 (R5). Cerrar cuenta inexistente")
    void cerrarCuentaInexistenteNoEliminaTest() {
        when(cuentaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(CuentaNoEncontradaException.class, () -> cuentaService.cerrar(99L));

        verify(cuentaRepository).findById(99L);
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P8. Cerrar cuenta con saldo cero")
    void cerrarCuentaSinSaldoLaEliminaTest() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", BigDecimal.ZERO);
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        cuentaService.cerrar(1L);

        verify(cuentaRepository).deleteById(1L);
    }

    @Test
    @DisplayName("P9 (R6). No cerrar cuenta con saldo positivo")
    void cerrarCuentaConSaldoLanzaExcepcionYSinEliminarTest() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", new BigDecimal("0.01"));
        cuenta.setId(1L);
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));

        assertThrows(CuentaConSaldoException.class, () -> cuentaService.cerrar(1L));

        verify(cuentaRepository).findById(1L);
        verify(cuentaRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("P10. Propagar falla del repositorio al cerrar")
    void cerrarPropagaFallaDelRepositorioTest() {
        Cuenta cuenta = new Cuenta("1000000000", "Ana López", BigDecimal.ZERO);
        cuenta.setId(1L);
        IllegalStateException fallaRepositorio = new IllegalStateException("Fallo al borrar");
        when(cuentaRepository.findById(1L)).thenReturn(Optional.of(cuenta));
        doThrow(fallaRepositorio).when(cuentaRepository).deleteById(1L);

        IllegalStateException excepcion = assertThrows(
                IllegalStateException.class,
                () -> cuentaService.cerrar(1L));

        assertSame(fallaRepositorio, excepcion);
        verify(cuentaRepository).deleteById(1L);
    }
}

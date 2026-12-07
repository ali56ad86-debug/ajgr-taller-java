package mx.taller.cuentas.service.impl;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import mx.taller.cuentas.model.Cuenta;
import mx.taller.cuentas.repository.CuentaRepository;
import mx.taller.cuentas.service.NumeroCuentaService;

public class CuentaServiceImplTest {

    private CuentaRepository repository;
    private NumeroCuentaService numeroCuentaService;
    private CuentaServiceImpl servicio;

    @BeforeEach
    void setUp() {
        repository = mock(CuentaRepository.class);
        numeroCuentaService = mock(NumeroCuentaService.class);
        servicio = new CuentaServiceImpl(repository, numeroCuentaService);
    }

    @Test
    void abrirGuardaCuentaNuevaConNumeroGenerado() {
        when(numeroCuentaService.siguiente()).thenReturn("1000000000");
        when(repository.save(any(Cuenta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cuenta cuenta = servicio.abrir("Ana Lopez", new BigDecimal("100.00"));

        assertEquals("1000000000", cuenta.getNumero());
        assertEquals("Ana Lopez", cuenta.getTitular());
        assertEquals(0, cuenta.getSaldo().compareTo(new BigDecimal("100.00")));
        verify(repository).save(cuenta);
    }
}

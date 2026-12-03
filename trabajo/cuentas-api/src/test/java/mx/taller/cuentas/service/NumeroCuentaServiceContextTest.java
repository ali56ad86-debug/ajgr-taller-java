package mx.taller.cuentas.service;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import mx.taller.cuentas.api.Application;
import mx.taller.cuentas.service.impl.NumeroCuentaServiceImpl;

@SpringBootTest(classes = Application.class)
class NumeroCuentaServiceContextTest {

    private final NumeroCuentaService numeroCuentaService;

    @Autowired
    NumeroCuentaServiceContextTest(NumeroCuentaService numeroCuentaService) {
        this.numeroCuentaService = numeroCuentaService;
    }

    @Test
    void contextoInyectaLaImplementacionDelServicio() {
        assertInstanceOf(NumeroCuentaServiceImpl.class, numeroCuentaService);
    }

    @Test
    void servicioDevuelveUnNumeroDeDiezDigitos() {
        assertTrue(numeroCuentaService.siguiente().matches("\\d{10}"));
    }
}
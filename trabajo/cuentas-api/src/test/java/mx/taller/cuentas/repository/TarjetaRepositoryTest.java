package mx.taller.cuentas.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ContextConfiguration;

import mx.taller.cuentas.api.Application;
import mx.taller.cuentas.enums.TipoTarjeta;
import mx.taller.cuentas.model.Tarjeta;

@DataJpaTest
@ContextConfiguration(classes = Application.class)
class TarjetaRepositoryTest {

    private final TarjetaRepository repository;
    private final TestEntityManager entityManager;

    @Autowired
    TarjetaRepositoryTest(TarjetaRepository repository, TestEntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Test
    void buscarPorNumeroEncuentraTarjetaExistenteYDevuelveVacioSiNoExiste() {
        Tarjeta guardada = repository.save(new Tarjeta(
                "4000123412341234", TipoTarjeta.CREDITO, new BigDecimal("2500.00")));
        Long id = guardada.getId();

        entityManager.flush();
        entityManager.clear();

        Tarjeta encontrada = repository.findByNumero("4000123412341234").orElseThrow();

        assertEquals(id, encontrada.getId());
        assertEquals("4000123412341234", encontrada.getNumero());
        assertEquals(TipoTarjeta.CREDITO, encontrada.getTipo());
        assertEquals(new BigDecimal("2500.00"), encontrada.getLimite());
        assertTrue(repository.findByNumero("9999999999999999").isEmpty());
    }
}
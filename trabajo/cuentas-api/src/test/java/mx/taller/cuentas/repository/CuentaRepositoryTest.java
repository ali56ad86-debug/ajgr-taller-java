package mx.taller.cuentas.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ContextConfiguration;

import mx.taller.cuentas.api.Application;
import mx.taller.cuentas.enums.EstadoCuenta;
import mx.taller.cuentas.model.Cuenta;

@DataJpaTest
@ContextConfiguration(classes = Application.class)
class CuentaRepositoryTest {

    private final CuentaRepository repository;
    private final TestEntityManager entityManager;

    @Autowired
    CuentaRepositoryTest(CuentaRepository repository, TestEntityManager entityManager) {
        this.repository = repository;
        this.entityManager = entityManager;
    }

    @Test
    void guardarCuentaNuevaGeneraId() {
        Cuenta cuenta = new Cuenta("1000000001", "Jesereth", new BigDecimal("100.00"));

        Cuenta guardada = repository.save(cuenta);

        assertNotNull(guardada.getId());
    }

    @Test
    void buscarPorIdRecuperaLosCamposDesdeLaBaseDeDatos() {
        Cuenta guardada = repository.save(
                new Cuenta("1000000001", "Jesereth", new BigDecimal("100.00")));
        Long id = guardada.getId();

        entityManager.flush();
        entityManager.clear();

        Cuenta recuperada = repository.findById(id).orElseThrow();

        assertEquals(id, recuperada.getId());
        assertEquals("1000000001", recuperada.getNumero());
        assertEquals("Jesereth", recuperada.getTitular());
        assertEquals(new BigDecimal("100.00"), recuperada.getSaldo());
        assertEquals(EstadoCuenta.ACTIVA, recuperada.getEstado());
    }

    @Test
    void buscarPorNumeroEncuentraCuentaExistenteYDevuelveVacioSiNoExiste() {
        Cuenta guardada = repository.save(
                new Cuenta("1000000001", "Jesereth", new BigDecimal("100.00")));
        Long id = guardada.getId();

        entityManager.flush();
        entityManager.clear();

        Cuenta encontrada = repository.findByNumero("1000000001").orElseThrow();

        assertEquals(id, encontrada.getId());
        assertEquals("1000000001", encontrada.getNumero());
        assertTrue(repository.findByNumero("9999999999").isEmpty());
    }

    @Test
    void eliminarCuentaHaceQueBuscarPorIdDevuelvaVacio() {
        Cuenta guardada = repository.save(
                new Cuenta("1000000001", "Jesereth", new BigDecimal("100.00")));
        Long id = guardada.getId();

        entityManager.flush();
        entityManager.clear();

        assertTrue(repository.findById(id).isPresent());

        repository.deleteById(id);
        entityManager.flush();
        entityManager.clear();

        assertTrue(repository.findById(id).isEmpty());
    }

    @Test
    void buscarPorTitularIgnoraMayusculasYDevuelveSoloCoincidencias() {
        repository.save(new Cuenta("1000000001", "Ana López", BigDecimal.ZERO));
        repository.save(new Cuenta("1000000002", "Bea Ruiz", BigDecimal.ZERO));
        repository.save(new Cuenta("1000000003", "Joana Díaz", BigDecimal.ZERO));

        entityManager.flush();
        entityManager.clear();

        List<Cuenta> encontradas = repository.findByTitularContainingIgnoreCase("ANA");

        assertEquals(2, encontradas.size());
        Set<String> titulares = encontradas.stream()
                .map(Cuenta::getTitular)
                .collect(Collectors.toSet());
        assertEquals(Set.of("Ana López", "Joana Díaz"), titulares);
    }

    @Test
    void guardarNumeroDuplicadoEsRechazadoPorLaBaseDeDatos() {
        repository.saveAndFlush(
                new Cuenta("1000000001", "Ana López", BigDecimal.ZERO));
        Cuenta duplicada = new Cuenta("1000000001", "Bea Ruiz", BigDecimal.ZERO);

        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(duplicada));
    }
}

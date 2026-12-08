package mx.taller.cuentas.model;
import java.math.BigDecimal;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.MontoInvalidoException;
import mx.taller.cuentas.exception.SaldoInsuficienteException;
import mx.taller.cuentas.enums.EstadoCuenta;
import mx.taller.cuentas.exception.CuentaBloqueadaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;


public class CuentaTest {
    private Cuenta cuenta;


    @BeforeEach
    public void preparar() {
        cuenta = new Cuenta("1000000000", "Rocio Juarez", new BigDecimal("1000.00"));
        
    }


    @Test
    @DisplayName("Ciclo 1: Guarda el numero y nace sin ID")
    public void crearCuenta() {
        assertEquals("1000000000", cuenta.getNumero());
        assertNull(cuenta.getId());
    }

    @Test
    @DisplayName("Ciclo 2: Rechaza un titular en blanco")
    public void titularEnBlancoLanzaDatoInvalidoException() {
        assertThrows(DatoInvalidoException.class, () ->
            new Cuenta("1000000001", " ", new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("Ciclo 2: Rechaza un titular nulo")
    public void titularNuloLanzaDatoInvalidoException() {
        assertThrows(DatoInvalidoException.class, () ->
            new Cuenta("1000000001", null, new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("Ciclo 3: Rechaza un saldo inicial negativo")
    public void saldoInicialNegativoLanzaMontoInvalidoException() {
        assertThrows(MontoInvalidoException.class, () ->
            new Cuenta("1000000002", "Ana Lopez", new BigDecimal("-0.01")));
    }

    @Test
    @DisplayName("Ciclo 4: Abonar deja el saldo en 150.00")
    public void abonarIncrementaElSaldo() {
        Cuenta cuentaAbono = new Cuenta(
            "1000000003",
            "Ana Lopez",
            new BigDecimal("100.00")
        );
        cuentaAbono.abonar(new BigDecimal("50.00"));
        assertEquals(0, cuentaAbono.getSaldo().compareTo(new BigDecimal("150.00")));
    }


    @Test
    @DisplayName("Ciclo 5: Abonar cero o negativo rechaza el monto")
    public void abonarCeroONegativoLanzaMontoInvalidoException() {
        assertThrows(MontoInvalidoException.class, () ->
            cuenta.abonar(BigDecimal.ZERO));
        assertEquals(0, cuenta.getSaldo().compareTo(new BigDecimal("1000.00")));

        assertThrows(MontoInvalidoException.class, () ->
            cuenta.abonar(new BigDecimal("-0.01")));
        assertEquals(0, cuenta.getSaldo().compareTo(new BigDecimal("1000.00")));
    }

    @Test
    @DisplayName("Ciclo 6: Cargar 30.00 deja el saldo en 70.00")
    public void cargarDisminuyeElSaldo() {
        Cuenta cuentaCarga = new Cuenta(
            "1000000004",
            "Ana Lopez",
            new BigDecimal("100.00")
        );
        cuentaCarga.cargar(new BigDecimal("30.00"));
        assertEquals(0, cuentaCarga.getSaldo().compareTo(new BigDecimal("70.00")));
    }

    @Test
    @DisplayName("Ciclo 7: Cargar cero o negativo rechaza el monto")
    public void cargarCeroONegativoLanzaMontoInvalidoException() {
        assertThrows(MontoInvalidoException.class, () ->
            cuenta.cargar(BigDecimal.ZERO));
        assertEquals(0, cuenta.getSaldo().compareTo(new BigDecimal("1000.00")));

        assertThrows(MontoInvalidoException.class, () ->
            cuenta.cargar(new BigDecimal("-0.01")));
        assertEquals(0, cuenta.getSaldo().compareTo(new BigDecimal("1000.00")));
    }

    @Test
    @DisplayName("Ciclo 8 R3: Cargar más que el saldo es insuficiente")
    public void cargarMasQueElSaldoEsInsuficiente() {
        Cuenta cuentaCarga = new Cuenta(
            "1000000005",
            "Ana Lopez",
            new BigDecimal("100.00")
        );

        assertThrows(SaldoInsuficienteException.class, () ->
            cuentaCarga.cargar(new BigDecimal("100.01")));
        assertEquals(0, cuentaCarga.getSaldo().compareTo(new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("Ciclo 9: Estado inicial es ACTIVA")
    public void estadoInicialEsActiva() {
        assertEquals(EstadoCuenta.ACTIVA, cuenta.getEstado());
    }

    @Test
    @DisplayName("Ciclo 9: Toda cuenta nueva nace ACTIVA")
    public void cuentaNuevaNaceActiva() {
        assertEquals(EstadoCuenta.ACTIVA, cuenta.getEstado());
    }

    @Test
    @DisplayName("Ciclo 10: Estado cambia a BLOQUEADA")
    public void estadoCuentaCambiaABloqueada() {
        cuenta.bloquear();
        assertEquals(EstadoCuenta.BLOQUEADA, cuenta.getEstado());
    }

    @Test
    @DisplayName("Ciclo 10: Abonar en cuenta bloqueada lanza CuentaBloqueadaException")
    public void abonarEnCuentaBloqueadaLanzaCuentaBloqueadaException() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () ->
            cuenta.abonar(new BigDecimal("100.00")));
    }

    @Test
    @DisplayName("Ciclo 10: Cargar en cuenta bloqueada lanza CuentaBloqueadaException")
    public void cargarEnCuentaBloqueadaLanzaCuentaBloqueadaException() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () ->
            cuenta.cargar(new BigDecimal("50.00")));
    }

    @Test
    @DisplayName("Ciclo 11: desbloquear() la devuelve a ACTIVA")
    public void desbloquearDevuelveCuentaActiva() {
        cuenta.bloquear();
        cuenta.desbloquear();
        assertEquals(EstadoCuenta.ACTIVA, cuenta.getEstado());
    }

    @Test
    @DisplayName("Ciclo 12: Una cuenta bloqueada no acepta abonos")
    public void cuentaBloqueadaNoAceptaAbonos() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () ->
            cuenta.abonar(new BigDecimal("100.00")));
        assertEquals(0, cuenta.getSaldo().compareTo(new BigDecimal("1000.00")));
    }

    @Test
    @DisplayName("Ciclo 13: Una cuenta bloqueada no acepta cargas")
    public void cuentaBloqueadaNoAceptaCargas() {
        cuenta.bloquear();
        assertThrows(CuentaBloqueadaException.class, () ->
            cuenta.cargar(new BigDecimal("100.00")));
        assertEquals(0, cuenta.getSaldo().compareTo(new BigDecimal("1000.00")));
    }

    @Test
    @DisplayName("Ciclo 14: Actualiza el titular")
    public void actualizarTitularCambiaTitular() {
        cuenta.actualizarTitular("Ana María López");
        assertEquals("Ana María López", cuenta.getTitular());
    }

    @Test
    @DisplayName("Ciclo 15 (R1): Rechaza titular vacío o nulo al actualizar")
    public void actualizarTitularVacioONuloLanzaExcepcionYSinCambios() {
        String titularOriginal = cuenta.getTitular();

        assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular(" "));
        assertEquals(titularOriginal, cuenta.getTitular());

        assertThrows(DatoInvalidoException.class, () -> cuenta.actualizarTitular(null));
        assertEquals(titularOriginal, cuenta.getTitular());
    }
}
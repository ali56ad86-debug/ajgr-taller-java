package mx.taller.cuentas.model;

import java.math.BigDecimal;
import lombok.Getter;

import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.MontoInvalidoException;
import mx.taller.cuentas.exception.SaldoInsuficienteException;
import mx.taller.cuentas.exception.CuentaBloqueadaException;
import mx.taller.cuentas.enums.EstadoCuenta;

@Getter
public class Cuenta {

    private Long id;
    private String numero;
    private String titular;
    private BigDecimal saldo;
    private EstadoCuenta estado;

    public void setId(Long id) {
        this.id = id;
    }

    public Cuenta(String numero, String titular, BigDecimal saldo) {
        validarTitular(titular);
        if (saldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new MontoInvalidoException("El saldo inicial no puede ser negativo");
        }
        this.numero = numero;
        this.titular = titular;
        this.saldo = saldo;
        this.estado = EstadoCuenta.ACTIVA;
    }

    private void validarTitular(String titular) {
        if (titular == null || titular.isBlank()) {
            throw new DatoInvalidoException("El titular no puede ser nulo ni estar vacío");
        }
    }

    public void actualizarTitular(String titular) {
        validarTitular(titular);
        this.titular = titular;
    }

    public void bloquear() {
        this.estado = EstadoCuenta.BLOQUEADA;
    }

    public void desbloquear() {
        this.estado = EstadoCuenta.ACTIVA;
    }

    public void cargar(BigDecimal monto) {
        if (estado == EstadoCuenta.BLOQUEADA) {
            throw new CuentaBloqueadaException("La cuenta está bloqueada");
        }
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MontoInvalidoException("El monto a cargar debe ser positivo");
        }
        if (saldo.compareTo(monto) < 0) {
            throw new SaldoInsuficienteException("Saldo insuficiente");
        }
        saldo = saldo.subtract(monto);
    }

    public void abonar(BigDecimal monto) {
        if (estado == EstadoCuenta.BLOQUEADA) {
            throw new CuentaBloqueadaException("La cuenta está bloqueada");
        }
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MontoInvalidoException("El monto a abonar debe ser positivo");
        }
        saldo = saldo.add(monto);
    }

    public void setId(Long id) {
        this.id = id;
    }
}
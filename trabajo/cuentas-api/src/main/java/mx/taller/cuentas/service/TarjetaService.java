package mx.taller.cuentas.service;

import java.math.BigDecimal;

import mx.taller.cuentas.enums.TipoTarjeta;
import mx.taller.cuentas.model.Tarjeta;

public interface TarjetaService {

    Tarjeta crear(String numero, TipoTarjeta tipo, BigDecimal limite);

    Tarjeta buscarPorId(Long id);
}
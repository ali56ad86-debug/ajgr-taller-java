package mx.taller.cuentas.service;

import java.math.BigDecimal;
import java.util.List;

import mx.taller.cuentas.enums.TipoTarjeta;
import mx.taller.cuentas.model.Tarjeta;

public interface TarjetaService {

    List<Tarjeta> listar();

    Tarjeta crear(String numero, TipoTarjeta tipo, BigDecimal limite);

    Tarjeta actualizar(Long id, TipoTarjeta tipo, BigDecimal limite);

    Tarjeta buscarPorId(Long id);

    void eliminar(Long id);
}
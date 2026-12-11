package mx.taller.cuentas.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import mx.taller.cuentas.enums.TipoTarjeta;

@Getter
@Setter
public class TarjetaRequestDto {

    private String numero;
    private TipoTarjeta tipo;
    private BigDecimal limite;
}
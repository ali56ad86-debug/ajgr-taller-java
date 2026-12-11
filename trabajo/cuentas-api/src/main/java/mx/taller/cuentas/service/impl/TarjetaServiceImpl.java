package mx.taller.cuentas.service.impl;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import mx.taller.cuentas.enums.TipoTarjeta;
import mx.taller.cuentas.exception.DatoInvalidoException;
import mx.taller.cuentas.exception.TarjetaNoEncontradaException;
import mx.taller.cuentas.model.Tarjeta;
import mx.taller.cuentas.repository.TarjetaRepository;
import mx.taller.cuentas.service.TarjetaService;

@Service
public class TarjetaServiceImpl implements TarjetaService {

    private final TarjetaRepository tarjetaRepository;

    public TarjetaServiceImpl(TarjetaRepository tarjetaRepository) {
        this.tarjetaRepository = tarjetaRepository;
    }

    @Override
    public List<Tarjeta> listar() {
        return tarjetaRepository.findAll();
    }

    @Override
    public Tarjeta crear(String numero, TipoTarjeta tipo, BigDecimal limite) {
        validarLimite(limite);
        return tarjetaRepository.save(new Tarjeta(numero, tipo, limite));
    }

    @Override
    public Tarjeta actualizar(Long id, TipoTarjeta tipo, BigDecimal limite) {
        validarLimite(limite);
        Tarjeta tarjeta = buscarPorId(id);
        tarjeta.actualizar(tipo, limite);
        return tarjetaRepository.save(tarjeta);
    }

    @Override
    public Tarjeta buscarPorId(Long id) {
        return tarjetaRepository.findById(id)
                .orElseThrow(() -> new TarjetaNoEncontradaException(id));
    }

    @Override
    public void eliminar(Long id) {
        buscarPorId(id);
        tarjetaRepository.deleteById(id);
    }

    private void validarLimite(BigDecimal limite) {
        if (limite == null || limite.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DatoInvalidoException("El límite debe ser mayor que cero");
        }
    }
}
package com.alura.conversor.service;

import com.alura.conversor.model.Conversion;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Encapsula la lÃ³gica de negocio de validaciÃ³n de monedas y cÃ¡lculo de conversiones.
 */
public class ConversionService {

    private final ExchangeRateClient exchangeRateClient;
    private final Set<String> monedasSoportadas;

    public ConversionService(ExchangeRateClient exchangeRateClient, List<String> monedasDeInteres) {
        this.exchangeRateClient = exchangeRateClient;
        this.monedasSoportadas = new HashSet<>();
        monedasDeInteres.stream()
                .map(String::toUpperCase)
                .forEach(this.monedasSoportadas::add);
    }

    public Set<String> getMonedasSoportadas() {
        return Collections.unmodifiableSet(monedasSoportadas);
    }

    public Conversion convertir(BigDecimal monto, String origen, String destino) throws ExchangeRateException {
        validarMoneda(origen);
        validarMoneda(destino);
        BigDecimal tasa = exchangeRateClient.fetchRate(origen, destino);
        BigDecimal resultado = monto.multiply(tasa).setScale(3, RoundingMode.HALF_UP);
        return new Conversion(origen, destino, monto.setScale(3, RoundingMode.HALF_UP), resultado, tasa, LocalDateTime.now());
    }

    private void validarMoneda(String codigo) throws ExchangeRateException {
        if (!monedasSoportadas.contains(codigo.toUpperCase())) {
            throw new ExchangeRateException("La moneda " + codigo + " no estÃ¡ soportada en este conversor");
        }
    }
}

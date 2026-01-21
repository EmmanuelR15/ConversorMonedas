package com.alura.conversor.service;

import com.alura.conversor.model.Conversion;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Properties;

/**
 * Encapsula la logica de negocio de validacion de monedas y calculo de conversiones.
 */
public class ConversionService {

    private static final String SUPPORTED_CURRENCIES_PROPERTY = "supported.currencies";

    private final ExchangeRateClient exchangeRateClient;
    private final Set<String> monedasSoportadas;

    public ConversionService(ExchangeRateClient exchangeRateClient) {
        this(exchangeRateClient, cargarMonedasDesdeProperties());
    }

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
            throw new ExchangeRateException("La moneda " + codigo + " no esta soportada en este conversor");
        }
    }

    private static List<String> cargarMonedasDesdeProperties() {
        Properties properties = new Properties();
        try (InputStream input = Thread.currentThread().getContextClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new IllegalStateException("No se encontro el archivo application.properties en el classpath");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron leer las monedas soportadas desde application.properties", e);
        }

        String value = properties.getProperty(SUPPORTED_CURRENCIES_PROPERTY);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("La propiedad " + SUPPORTED_CURRENCIES_PROPERTY + " no esta definida o esta vacia");
        }

        return Arrays.stream(value.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}

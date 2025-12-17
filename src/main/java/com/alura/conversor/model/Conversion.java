package com.alura.conversor.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Value Object que describe una conversiÃ³n realizada por el usuario.
 */
public class Conversion {
    private final String monedaOrigen;
    private final String monedaDestino;
    private final BigDecimal montoOrigen;
    private final BigDecimal montoDestino;
    private final BigDecimal tasaAplicada;
    private final LocalDateTime fecha;

    public Conversion(String monedaOrigen, String monedaDestino, BigDecimal montoOrigen,
                      BigDecimal montoDestino, BigDecimal tasaAplicada, LocalDateTime fecha) {
        this.monedaOrigen = monedaOrigen;
        this.monedaDestino = monedaDestino;
        this.montoOrigen = montoOrigen;
        this.montoDestino = montoDestino;
        this.tasaAplicada = tasaAplicada;
        this.fecha = fecha;
    }

    public String getMonedaOrigen() {
        return monedaOrigen;
    }

    public String getMonedaDestino() {
        return monedaDestino;
    }

    public BigDecimal getMontoOrigen() {
        return montoOrigen;
    }

    public BigDecimal getMontoDestino() {
        return montoDestino;
    }

    public BigDecimal getTasaAplicada() {
        return tasaAplicada;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        return String.format("[%s] %s %s = %s %s (tasa %s)",
                fecha.format(formatter),
                montoOrigen,
                monedaOrigen,
                montoDestino,
                monedaDestino,
                tasaAplicada);
    }
}

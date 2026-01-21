package com.alura.conversor.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Representa una moneda soportada por el conversor.
 */
public class Moneda {
    private final String codigo;
    private final String nombre;
    private BigDecimal ultimaTasa;

    public Moneda(String codigo, String nombre) {
        this.codigo = Objects.requireNonNull(codigo, "El cÃ³digo de moneda no puede ser nulo").toUpperCase();
        this.nombre = Objects.requireNonNull(nombre, "El nombre de la moneda no puede ser nulo");
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public BigDecimal getUltimaTasa() {
        return ultimaTasa;
    }

    public void setUltimaTasa(BigDecimal ultimaTasa) {
        this.ultimaTasa = ultimaTasa;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}

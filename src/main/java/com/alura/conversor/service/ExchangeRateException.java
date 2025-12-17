package com.alura.conversor.service;

/**
 * ExcepciÃ³n checked para encapsular errores al consumir la API de tasas.
 */
public class ExchangeRateException extends Exception {
    public ExchangeRateException(String message) {
        super(message);
    }

    public ExchangeRateException(String message, Throwable cause) {
        super(message, cause);
    }
}

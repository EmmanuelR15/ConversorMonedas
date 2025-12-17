package com.alura.conversor.service;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Cliente HTTP encargado de comunicarse con la API pÃºblica exchangerate.host.
 */
public class ExchangeRateClient {

    private static final String BASE_URL = "https://api.exchangerate.host/convert";

    private final HttpClient httpClient;
    private final Gson gson;

    public ExchangeRateClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        this.gson = new Gson();
    }

    public BigDecimal fetchRate(String from, String to) throws ExchangeRateException {
        URI uri = URI.create(String.format("%s?from=%s&to=%s", BASE_URL, from, to));
        HttpRequest request = HttpRequest.newBuilder()
                .GET()
                .uri(uri)
                .timeout(Duration.ofSeconds(10))
                .build();
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new ExchangeRateException("La API respondiÃ³ con estado " + response.statusCode());
            }
            JsonObject json = gson.fromJson(response.body(), JsonObject.class);
            boolean success = json.get("success").getAsBoolean();
            if (!success) {
                throw new ExchangeRateException("La API no pudo procesar la conversiÃ³n solicitada");
            }
            JsonObject info = json.getAsJsonObject("info");
            BigDecimal rate = info.get("rate").getAsBigDecimal();
            if (rate.signum() <= 0) {
                throw new ExchangeRateException("La tasa recibida es invÃ¡lida");
            }
            return rate;
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExchangeRateException("No se pudo obtener la tasa de cambio", e);
        }
    }
}

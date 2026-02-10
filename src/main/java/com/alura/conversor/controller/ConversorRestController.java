package com.alura.conversor.controller;

import com.alura.conversor.model.Conversion;
import com.alura.conversor.service.ConversionHistoryService;
import com.alura.conversor.service.ConversionService;
import com.alura.conversor.service.ExchangeRateClient;
import com.alura.conversor.service.ExchangeRateException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * Controlador REST para las operaciones de conversión de monedas.
 */
@RestController
@RequestMapping("/api/conversor")
@CrossOrigin(origins = "*")
public class ConversorRestController {

    private final ConversionService conversionService;
    private final ConversionHistoryService historyService;

    public ConversorRestController() {
        this.conversionService = new ConversionService(new ExchangeRateClient());
        this.historyService = new ConversionHistoryService();
    }

    /**
     * Obtiene la lista de monedas soportadas.
     */
    @GetMapping("/monedas")
    public ResponseEntity<Map<String, Object>> obtenerMonedas() {
        Map<String, Object> response = new HashMap<>();
        Set<String> monedas = conversionService.getMonedasSoportadas();
        response.put("success", true);
        response.put("monedas", monedas);
        response.put("cantidad", monedas.size());
        return ResponseEntity.ok(response);
    }

    /**
     * Realiza una conversión de monedas.
     * Parámetros: monto, origen (código ISO), destino (código ISO)
     */
    @PostMapping("/convertir")
    public ResponseEntity<Map<String, Object>> convertir(
            @RequestParam BigDecimal monto,
            @RequestParam String origen,
            @RequestParam String destino) {

        Map<String, Object> response = new HashMap<>();

        try {
            if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                response.put("success", false);
                response.put("error", "El monto debe ser mayor a cero");
                return ResponseEntity.badRequest().body(response);
            }

            Conversion conversion = conversionService.convertir(monto, origen, destino);
            historyService.registrar(conversion);

            response.put("success", true);
            response.put("monto", conversion.getMontoOrigen());
            response.put("monedaOrigen", conversion.getMonedaOrigen());
            response.put("monedaDestino", conversion.getMonedaDestino());
            response.put("tasaCambio", conversion.getTasaAplicada());
            response.put("resultado", conversion.getMontoDestino());
            response.put("fecha", conversion.getFecha());

            return ResponseEntity.ok(response);
        } catch (ExchangeRateException e) {
            response.put("success", false);
            response.put("error", "Error al obtener la tasa de cambio: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error en la conversión: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Obtiene el historial de conversiones.
     */
    @GetMapping("/historial")
    public ResponseEntity<Map<String, Object>> obtenerHistorial() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("conversiones", historyService.obtenerHistorial());
        response.put("cantidad", historyService.obtenerHistorial().size());
        return ResponseEntity.ok(response);
    }

    /**
     * Limpia el historial de conversiones.
     */
    @PostMapping("/historial/limpiar")
    public ResponseEntity<Map<String, Object>> limpiarHistorial() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("mensaje", "Historial limpiado correctamente");
        return ResponseEntity.ok(response);
    }
}

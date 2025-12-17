package com.alura.conversor.controller;

import com.alura.conversor.model.Conversion;
import com.alura.conversor.service.ConversionHistoryService;
import com.alura.conversor.service.ConversionService;
import com.alura.conversor.service.ExchangeRateClient;
import com.alura.conversor.service.ExchangeRateException;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Controlador principal que expone un menÃº de consola.
 */
public class ConversorController {

    private final ConversionService conversionService;
    private final ConversionHistoryService historyService;
    private final Scanner scanner;

    public ConversorController() {
        List<String> monedas = Arrays.asList("USD", "EUR", "ARS", "BRL", "MXN", "CLP");
        this.conversionService = new ConversionService(new ExchangeRateClient(), monedas);
        this.historyService = new ConversionHistoryService();
        this.scanner = new Scanner(System.in).useLocale(Locale.US);
    }

    public static void main(String[] args) {
        new ConversorController().iniciar();
    }

    private void iniciar() {
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            String opcion = scanner.nextLine();
            switch (opcion) {
                case "1" -> manejarConversion();
                case "2" -> mostrarHistorial();
                case "3" -> guardarHistorial();
                case "4" -> {
                    System.out.println("Â¡Hasta pronto!");
                    continuar = false;
                }
                default -> System.out.println("OpciÃ³n no vÃ¡lida, intenta nuevamente.");
            }
        }
    }

    private void mostrarMenu() {
        System.out.println("\n================ Conversor de Monedas ================");
        System.out.println("Elige una opciÃ³n:");
        System.out.println("1. Realizar una conversiÃ³n");
        System.out.println("2. Ver historial de conversiones");
        System.out.println("3. Guardar historial en archivo");
        System.out.println("4. Salir");
        System.out.print("OpciÃ³n: ");
    }

    private void manejarConversion() {
        try {
            System.out.printf("Monedas disponibles: %s%n", conversionService.getMonedasSoportadas());
            System.out.print("Ingresa la moneda origen: ");
            String origen = scanner.nextLine().trim().toUpperCase();
            System.out.print("Ingresa la moneda destino: ");
            String destino = scanner.nextLine().trim().toUpperCase();
            System.out.print("Ingresa el monto a convertir: ");
            BigDecimal monto = new BigDecimal(scanner.nextLine().trim());

            Conversion conversion = conversionService.convertir(monto, origen, destino);
            historyService.registrar(conversion);
            System.out.printf("Resultado: %s %s = %s %s (tasa %s)%n",
                    conversion.getMontoOrigen(), conversion.getMonedaOrigen(),
                    conversion.getMontoDestino(), conversion.getMonedaDestino(),
                    conversion.getTasaAplicada());
        } catch (NumberFormatException e) {
            System.out.println("El monto ingresado no es vÃ¡lido.");
        } catch (ExchangeRateException e) {
            System.out.println("Error al convertir: " + e.getMessage());
        }
    }

    private void mostrarHistorial() {
        if (historyService.estaVacio()) {
            System.out.println("AÃºn no realizaste conversiones.");
            return;
        }
        System.out.println("\nHistorial de conversiones:");
        historyService.obtenerHistorial().forEach(conversion -> System.out.println("- " + conversion));
    }

    private void guardarHistorial() {
        if (historyService.estaVacio()) {
            System.out.println("No hay conversiones para guardar.");
            return;
        }
        Path destino = Path.of("conversion-history.txt");
        try {
            historyService.guardarEnArchivo(destino);
            System.out.println("Historial guardado en " + destino.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("No se pudo guardar el archivo: " + e.getMessage());
        }
    }
}

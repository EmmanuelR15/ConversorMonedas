package com.alura.conversor.service;

import com.alura.conversor.model.Conversion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConversionHistoryServiceTest {

    private final ConversionHistoryService historyService = new ConversionHistoryService();

    private Conversion crearConversionDummy() {
        return new Conversion(
                "USD",
                "ARS",
                new BigDecimal("100.000"),
                new BigDecimal("95000.000"),
                new BigDecimal("950.000"),
                LocalDateTime.now()
        );
    }

    @Test
    void estaVacio_DeberiaSerTrueAlInicio() {
        assertTrue(historyService.estaVacio());
        assertTrue(historyService.obtenerHistorial().isEmpty());
    }

    @Test
    void registrar_DeberiaAgregarConversionYMarcarNoVacio() {
        Conversion conversion = crearConversionDummy();

        historyService.registrar(conversion);

        assertFalse(historyService.estaVacio());
        List<Conversion> historial = historyService.obtenerHistorial();
        assertEquals(1, historial.size());
        assertSame(conversion, historial.get(0));

        assertThrows(UnsupportedOperationException.class, () -> historial.add(conversion));
    }

    @Test
    void guardarEnArchivo_DeberiaEscribirConversionesEnArchivo(@TempDir Path tempDir) throws IOException {
        Conversion c1 = crearConversionDummy();
        Conversion c2 = crearConversionDummy();
        historyService.registrar(c1);
        historyService.registrar(c2);

        Path archivo = tempDir.resolve("historial.txt");
        historyService.guardarEnArchivo(archivo);

        assertTrue(Files.exists(archivo));
        List<String> lineas = Files.readAllLines(archivo);
        assertEquals(2, lineas.size());
        assertEquals(c1.toString(), lineas.get(0));
        assertEquals(c2.toString(), lineas.get(1));
    }
}

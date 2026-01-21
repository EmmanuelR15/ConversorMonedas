package com.alura.conversor.service;

import com.alura.conversor.model.Conversion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Permite almacenar las conversiones realizadas en memoria y opcionalmente persistirlas en un archivo.
 */
public class ConversionHistoryService {

    private final List<Conversion> historial = new ArrayList<>();

    public void registrar(Conversion conversion) {
        historial.add(conversion);
    }

    public List<Conversion> obtenerHistorial() {
        return Collections.unmodifiableList(historial);
    }

    public void guardarEnArchivo(Path path) throws IOException {
        List<String> lineas = historial.stream().map(Conversion::toString).toList();
        Files.write(path, lineas);
    }

    public boolean estaVacio() {
        return historial.isEmpty();
    }
}

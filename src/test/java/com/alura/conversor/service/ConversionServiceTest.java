package com.alura.conversor.service;

import com.alura.conversor.model.Conversion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ConversionServiceTest {

    private ExchangeRateClient exchangeRateClient;
    private ConversionService conversionService;

    @BeforeEach
    void setUp() {
        exchangeRateClient = mock(ExchangeRateClient.class);
        conversionService = new ConversionService(exchangeRateClient, List.of("usd", "eur", "ars"));
    }

    @Test
    void convertir_DeberiaRealizarConversionExitosaCuandoMonedasValidas() throws ExchangeRateException {
        // Arrange
        BigDecimal monto = new BigDecimal("100");
        String origen = "USD";
        String destino = "EUR";
        BigDecimal tasa = new BigDecimal("1.5");

        when(exchangeRateClient.fetchRate(origen, destino)).thenReturn(tasa);

        // Act
        Conversion conversion = conversionService.convertir(monto, origen, destino);

        // Assert
        assertEquals(origen, conversion.getMonedaOrigen());
        assertEquals(destino, conversion.getMonedaDestino());
        assertEquals(monto.setScale(3, RoundingMode.HALF_UP), conversion.getMontoOrigen());
        assertEquals(monto.multiply(tasa).setScale(3, RoundingMode.HALF_UP), conversion.getMontoDestino());
        assertEquals(tasa, conversion.getTasaAplicada());
        verify(exchangeRateClient).fetchRate(origen, destino);
    }

    @Test
    void convertir_DeberiaLanzarExcepcionCuandoMonedaNoSoportada() {
        BigDecimal monto = new BigDecimal("100");
        String origen = "XYZ"; // moneda no soportada en la configuracin inicial
        String destino = "EUR";

        ExchangeRateException exception = assertThrows(
                ExchangeRateException.class,
                () -> conversionService.convertir(monto, origen, destino)
        );

        assertTrue(exception.getMessage().contains("XYZ"));
        verifyNoInteractions(exchangeRateClient);
    }

    @Test
    void constructor_DeberiaNormalizarMonedasASusCodigosEnMayusculas() {
        ConversionService service = new ConversionService(
                exchangeRateClient,
                List.of("usd", "EuR", "ars")
        );

        Set<String> soportadas = service.getMonedasSoportadas();

        assertTrue(soportadas.contains("USD"));
        assertTrue(soportadas.contains("EUR"));
        assertTrue(soportadas.contains("ARS"));
        assertFalse(soportadas.contains("usd"));
        assertFalse(soportadas.contains("EuR"));
    }
}

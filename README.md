# Conversor de Monedas (Challenge ONE)

AplicaciÃ³n de consola escrita en Java 17 que consulta la API pÃºblica [exchangerate.host](https://exchangerate.host/) para realizar conversiones en tiempo real. El proyecto sigue una arquitectura en capas (`model`, `service`, `controller`), maneja errores comunes y guarda el historial de operaciones.

## Requisitos

- JDK 17 instalado y configurado en el `PATH` (`java --version`).
- Apache Maven 3.8+ para compilar y ejecutar (`mvn --version`).
- ConexiÃ³n a internet para consumir la API.

## Estructura del proyecto

- `model`: entidades de dominio (`Moneda`, `Conversion`).
- `service`: consumo de API, lÃ³gica de negocio y almacenamiento del historial.
- `controller`: menÃº de consola que interactÃºa con el usuario.

```
src/main/java/com/alura/conversor
 â”œâ”€ model
 â”œâ”€ service
 â””â”€ controller
```

## Uso

```bash
mvn clean package
mvn exec:java
```

El menÃº principal permite:

1. Elegir dos monedas soportadas (USD, EUR, ARS, BRL, MXN, CLP) y realizar la conversiÃ³n.
2. Consultar el historial de conversiones en la sesiÃ³n actual.
3. Guardar el historial en `conversion-history.txt` (ignorado en Git).
4. Salir.

### Ejemplo de salida

```
================ Conversor de Monedas ================
Monedas disponibles: [USD, BRL, CLP, MXN, EUR, ARS]
Ingresa la moneda origen: USD
Ingresa la moneda destino: ARS
Ingresa el monto a convertir: 100
Resultado: 100.000 USD = 95,000.000 ARS (tasa 950.000)
```

*(Los valores dependen de la tasa en tiempo real reportada por la API.)*

## Manejo de errores

- ValidaciÃ³n de cÃ³digos de moneda antes de llamar a la API.
- Mensajes claros cuando la API no responde o regresa datos invÃ¡lidos.
- Control de excepciones por montos no numÃ©ricos en el menÃº.

## Historial de conversiones

Las operaciones se almacenan en memoria durante la sesiÃ³n y pueden exportarse en cualquier momento con la opciÃ³n 3 del menÃº. El archivo generado queda en la raÃ­z con formato plano.

## PrÃ³ximos pasos sugeridos

- AÃ±adir mÃ¡s monedas configurables desde un archivo properties.
- Construir pruebas unitarias para el `ConversionService` (mock del cliente HTTP).
- Empaquetar en un contenedor Docker para despliegue mÃ¡s sencillo.

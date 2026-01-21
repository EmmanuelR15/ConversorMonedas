# Conversor de Monedas (Challenge ONE)

Aplicacion de consola escrita en Java 17 que consulta la API publica [exchangerate.host](https://exchangerate.host/) para realizar conversiones en tiempo real. El proyecto sigue una arquitectura en capas (`model`, `service`, `controller`), maneja errores comunes, lee las monedas soportadas desde `application.properties` y guarda el historial de operaciones.

## Requisitos

- JDK 17 instalado y configurado en el `PATH` (`java --version`).
- Apache Maven 3.8+ para compilar (`mvn --version`).
- Conexion a internet para consumir la API.

## Estructura del proyecto

- `model`: entidades de dominio (`Moneda`, `Conversion`).
- `service`: consumo de API, logica de negocio y almacenamiento del historial.
- `controller`: menu de consola que interactua con el usuario.

```text
src/main/java/com/alura/conversor
 ├─ model
 ├─ service
 └─ controller
```

## Como ejecutar

### Opcion 1: Ejecutar el JAR (Recomendado)

El proyecto genera un JAR ejecutable con todas las dependencias incluidas:

```bash
# Compilar y generar el JAR
mvn clean package

# Ejecutar el JAR
java -jar target/conversor-monedas-1.0.0.jar
```

### Opcion 2: Ejecutar con Maven

```bash
mvn clean package
mvn exec:java
```

### Ejecutar tests

```bash
mvn test
```

**Nota:** Los mensajes de la aplicacion no contienen acentos para garantizar compatibilidad universal en cualquier consola sin configuracion adicional.

## Funcionalidades

El menu principal permite:

1. Elegir dos monedas soportadas (configuradas en `src/main/resources/application.properties`) y realizar la conversion en tiempo real usando la API `exchangerate.host`.
2. Consultar el historial de conversiones en la sesion actual.
3. Guardar el historial en `conversion-history.txt` (ignorado en Git).
4. Salir de la aplicacion.

## Ejemplo de uso en consola

```text
================ Conversor de Monedas ================
Elige una opcion:
1. Realizar una conversion
2. Ver historial de conversiones
3. Guardar historial en archivo
4. Salir
Opcion: 1

Monedas disponibles: [USD, EUR, ARS, BRL, MXN, CLP]
Ingresa la moneda origen: USD
Ingresa la moneda destino: ARS
Ingresa el monto a convertir: 100
Resultado: 100.000 USD = 95000.000 ARS (tasa 950.000)
```

*(Los valores dependen de la tasa en tiempo real reportada por la API.)*

## Manejo de errores

- Validacion de codigos de moneda antes de llamar a la API.
- Mensajes claros cuando la API no responde o regresa datos invalidos.
- Control de excepciones por montos no numericos en el menu.

## Historial de conversiones

Las operaciones se almacenan en memoria durante la sesion y pueden exportarse en cualquier momento con la opcion 3 del menu. El archivo generado queda en la raiz con formato plano.

## Tecnologias utilizadas

- **Java 17**: Lenguaje de programacion
- **Apache Maven**: Herramienta de construccion y gestion de dependencias
- **Gson 2.11.0**: Parseo de JSON de la API de tipos de cambio
- **JUnit 5.10.2**: Framework de pruebas unitarias
- **Mockito 5.11.0**: Framework de mocking para pruebas
- **Spring Boot Starter 3.2.0**: Dependencia base (opcional, no se usa Spring Boot activamente)

## Caracteristicas tecnicas

- **JAR ejecutable**: El proyecto genera un JAR con todas las dependencias incluidas (`jar-with-dependencies`)
- **Compatibilidad universal**: Mensajes sin acentos para funcionar en cualquier consola
- **Arquitectura en capas**: Separacion clara entre modelo, servicios y controlador
- **Manejo de excepciones**: Excepciones personalizadas para errores de API
- **Configuracion externa**: Monedas soportadas configuradas en `application.properties`
- **Tests unitarios**: Cobertura de pruebas para servicios principales

## Proximos pasos sugeridos

- Exponer una API REST (por ejemplo con Spring Boot) para consumir el conversor desde otras aplicaciones.
- Anadir pruebas de integracion que cubran el flujo completo de conversion.
- Empaquetar en un contenedor Docker para despliegue mas sencillo.

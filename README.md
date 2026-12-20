# Tarea 3 - Ingeniería de Software: validador de préstamos

API REST que valida una solicitud de préstamo de la Biblioteca Central, desarrollada con TDD (Rojo, Verde y Refactoring) y analizada con SonarQube.

- **Estudiante:** José Manuel Villablanca
- **Usuario de GitHub:** [JoseManuVillablanca](https://github.com/JoseManuVillablanca)
- **Repositorio:** https://github.com/JoseManuVillablanca/tarea3-villablanca-jose

## Requisitos

- Java 21
- Maven (se usa el wrapper `./mvnw`, no hace falta instalarlo)
- Spring Boot 4.2.1, con Spring Web y Spring Boot Starter Test. El plugin de JaCoCo (0.8.16) mide la cobertura.

## Cómo ejecutar

```bash
./mvnw spring-boot:run      # levanta la API en http://localhost:8080
./mvnw test                 # ejecuta las pruebas
./mvnw clean verify         # pruebas + informe de cobertura en target/site/jacoco/
```

## Endpoint

`POST /api/prestamos/validar`, con un cuerpo JSON que trae la solicitud en una sola cadena de 5 campos separados por coma:

```text
codigo_libro,rut_usuario,tipo_usuario,fecha_prestamo,fecha_devolucion
```

### Ejemplo con `curl`: solicitud válida (HTTP 200)

```bash
curl -s -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10,2026-11-17"}'
```

```json
{"valido":true,"mensaje":"Préstamo validado correctamente","timestamp":"2026-12-20T10:20:00Z"}
```

### Ejemplo con errores (HTTP 200)

RUT con dígito verificador incorrecto y plazo excedido para un estudiante (8 días):

```bash
curl -s -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena":"INF-0042,20.345.678-5,estudiante,2026-11-10,2026-11-18"}'
```

```json
{
  "valido": false,
  "errores": [
    { "campo": "rut_usuario", "mensaje": "Dígito verificador incorrecto" },
    { "campo": "fecha_devolucion", "mensaje": "El plazo excede el máximo permitido para el tipo de usuario" }
  ],
  "timestamp": "2026-12-20T10:20:00Z"
}
```

### Ejemplo con cadena mal formada (HTTP 400)

```bash
curl -s -i -X POST http://localhost:8080/api/prestamos/validar \
  -H "Content-Type: application/json" \
  -d '{"cadena":"INF-0042,20.345.678-6,estudiante,2026-11-10"}'
```

```json
{
  "valido": false,
  "errores": [
    { "campo": "cadena", "mensaje": "La cadena debe contener exactamente 5 campos" }
  ],
  "timestamp": "2026-12-20T10:20:00Z"
}
```

## Ramas

| Rama | Contenido |
| --- | --- |
| `main` | Proyecto base |
| `develop` | Rama de integración (la que se revisa) |
| `feature/TDD_Rojo` | Esqueleto de clases y pruebas que fallan (`rojo:`) |
| `feature/TDD_Verde` | Implementación mínima, todas las pruebas pasan (`verde:`) |
| `feature/TDD_Refactoring` | Código mejorado con las pruebas en verde (`refactor:`) |
| `feature/SonarQube` | Correcciones del análisis de SonarQube (`sonar:`) |

## Informe SonarQube

El análisis se ejecutó sobre `develop` con SonarQube 26.12 local (perfil de calidad por defecto) y el informe de cobertura de JaCoCo:

```bash
./mvnw clean verify org.sonarsource.scanner.maven:sonar-maven-plugin:5.9.0.7382:sonar \
  -Dsonar.projectKey=tarea3 -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<TOKEN>
```

### Tabla 1: métricas antes y después de las mejoras

| Métrica | Antes | Después |
| --- | --- | --- |
| Bugs | 2 | 0 |
| Vulnerabilidades | 0 | 0 |
| Cobertura | 96,7 % | 96,7 % |
| Code Smells | 0 | 0 |

### Tabla 2: commits de `feature/SonarQube`

| Commit | Problema reportado por SonarQube | Cambio realizado |
| --- | --- | --- |
| e79629e | `java:S2677`: el valor devuelto por `readLine()` se descartaba en `CatalogoLibros` | Se leen las líneas con `lines().skip(1)` dentro de un try-with-resources, que además cierra el `BufferedReader` |
| 9d2d72b | `java:S2201`: el resultado de `trim()` no se usaba en `PrestamoValidator` | Se eliminó la llamada `tipo.trim();`, que no tenía efecto |

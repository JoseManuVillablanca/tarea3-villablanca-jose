# Tarea 3 - Ingeniería de Software: validador de préstamos

- **Estudiante:** José Manuel Villablanca
- **Usuario de GitHub:** JoseManuVillablanca
- **Repositorio:** https://github.com/JoseManuVillablanca/tarea3-villablanca-jose

## Requisitos

- Java 21
- Maven (se usa el wrapper `./mvnw`, no hace falta instalarlo)
- Spring Boot 4.2.1

## Cómo ejecutar

```bash
./mvnw spring-boot:run      # levanta la API en http://localhost:8080
./mvnw clean verify         # compila, ejecuta las pruebas y genera la cobertura (JaCoCo)
```

El informe de cobertura queda en `target/site/jacoco/`.

# Matemáticas – Aprendiz 01

Solución de la actividad SENA: servicio de fracciones (variante 01) y simulador de consolidado de notas (variante 02).

## Estructura

- `servicio-01-fracciones/`: API REST de fracciones, puerto 8080.
- `simulador-02-notas/`: API REST que consume estadística descriptiva, puerto 8081.
- `proveedor-simulado-02/`: proveedor temporal de respuestas fijas, puerto 8090. Solo sirve para pruebas locales; no reemplaza el servicio del aprendiz 02.
- `contratos-originales/`: copias intactas de los tres YAML recibidos.
- `BITACORA_IA.md`: reglas, prompts, decisiones, pruebas y estado de integración.

Java 21 está configurado; es compatible con el requisito Java 17 o superior de Spring Boot 3. Cada proyecto es Maven independiente.

## Abrir y ejecutar

Abrir cada carpeta como proyecto Maven en IntelliJ IDEA. Ejecutar `mvn test` y luego `mvn spring-boot:run` desde la carpeta del proyecto correspondiente.

### Servicio de fracciones

```bash
cd servicio-01-fracciones
mvn test
mvn spring-boot:run
```

Queda en `http://localhost:8080`.

### Proveedor temporal (primero)

```bash
cd proveedor-simulado-02
mvn test
mvn spring-boot:run
```

Queda en `http://localhost:8090`. Devuelve una respuesta fija basada en el ejemplo del contrato de estadística. No calcula estadísticas.

### Simulador (después)

```bash
cd simulador-02-notas
mvn test
mvn spring-boot:run
```

Por defecto consulta `http://localhost:8090`, para trabajar con el proveedor temporal. Para cambiarlo sin modificar código:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--proveedor.url=http://localhost:8080
```

Cuando el aprendiz 02 entregue su IP y tenga su API ejecutándose en el puerto indicado:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--proveedor.url=http://IP-DEL-APRENDIZ-02:8080
```

Reemplazar `IP-DEL-APRENDIZ-02` por la dirección real. El servicio del aprendiz 02 debe exponer `POST /api/estadistica/resumen` con el contrato recibido.

## Ejemplos rápidos

Multiplicar fracciones:

```bash
curl -X POST http://localhost:8080/api/fracciones/multiplicar -H "Content-Type: application/json" -d '{"a":{"numerador":3,"denominador":4},"b":{"numerador":2,"denominador":9}}'
```

Simplificar:

```bash
curl -X POST http://localhost:8080/api/fracciones/simplificar -H "Content-Type: application/json" -d '{"numerador":18,"denominador":24}'
```

Simular notas:

```bash
curl -X POST http://localhost:8081/api/simulador/notas -H "Content-Type: application/json" -d '{"estudiantes":[{"nombre":"Ana","notas":[3.5,4.0,2.8]},{"nombre":"Luis","notas":[2.0,3.1]}]}'
```

Con el proveedor temporal, la media fija de ejemplo es 2.50 para cada estudiante; por eso ambos aparecerán como REPROBADO. El resultado cambiará al conectarse al servicio real.

## Contratos

Los contratos originales están guardados sin modificaciones en `contratos-originales/`. Los YAML son la fuente de verdad. Las notas técnicas NT-01, NT-02 y NT-02-S contradicen las reglas principales o los esquemas; se documentaron y no se implementaron. Ver `BITACORA_IA.md`.

# Bitácora de uso de IA

**Aprendiz:** 01  
**Nombre:** Yoalmi Betancourt
**Servicio:** 01 – Fracciones  
**Simulador:** 02 – Consolidado de notas de un curso  
**Compañero proveedor:** Aprendiz 02 – Maria Fernanda M G 
**Repositorio:** [Pegar enlace de GitHub]

## 1. Reglas del contrato del servicio (con mis palabras)

### `POST /api/fracciones/multiplicar`
- Recibe dos fracciones `a` y `b`, cada una con `numerador` y `denominador` enteros.
- Los valores de entrada no pueden superar 1.000.000 en valor absoluto.
- Ningún denominador puede ser cero.
- Multiplica numeradores entre sí y denominadores entre sí; entrega el resultado simplificado.
- El signo queda en el numerador y el denominador siempre es positivo.
- Si el resultado vale cero, la respuesta debe ser `0/1`.
- Éxito: HTTP 200 con únicamente `numerador` y `denominador` enteros.
- Errores HTTP 400: `DENOMINADOR_CERO`, `FUERA_DE_RANGO` o `SOLICITUD_INVALIDA`.

### `POST /api/fracciones/simplificar`
- Recibe `numerador` y `denominador` enteros.
- Aplica los mismos límites, validación de denominador, simplificación, manejo del signo y regla de cero.
- Éxito: HTTP 200 con únicamente `numerador` y `denominador`.
- Errores HTTP 400: `DENOMINADOR_CERO`, `FUERA_DE_RANGO` o `SOLICITUD_INVALIDA`.

## 2. Reglas del contrato del simulador (con mis palabras)

### `POST /api/simulador/notas`
- Recibe entre 1 y 30 estudiantes. Cada estudiante debe tener un nombre no vacío y una lista de notas.
- Cada nota debe estar entre 0 y 5.
- Para cada estudiante, envía su lista al proveedor mediante `POST /api/estadistica/resumen`; el simulador no calcula la media.
- Usa la media recibida: `APROBADO` cuando sea mayor o igual a 3.00; en caso contrario `REPROBADO`.
- Cuenta aprobados y reprobados.
- HTTP 200 devuelve `estudiantes` (nombre, media y estado), `aprobados` y `reprobados`.
- HTTP 400 `SOLICITUD_INVALIDA` si falla una validación propia; no se llama al proveedor.
- HTTP 422 `DATOS_RECHAZADOS` si el proveedor responde 400; se copia el mensaje del proveedor.
- HTTP 503 `PROVEEDOR_NO_DISPONIBLE` si no responde, excede 2 segundos o responde 5xx.
- La URL se configura con `proveedor.url`; no se fija dentro del código. El tiempo máximo de espera es 2 segundos.
- Los decimales se manejan con `BigDecimal`, nunca `double` ni `float`.

## 3. Prompts usados (herramienta, prompt, qué acepté y qué rechacé)

**Herramienta:** ChatGPT.  
**Prompt de implementación:** “Actúa como desarrollador Java senior con Spring Boot 3. Implementa el contrato OpenAPI de la variante 01 en Java 21 y Maven, grupo `co.sena.adso`. Conserva exactamente rutas, campos, tipos y códigos. Usa enteros/BigInteger para fracciones exactas y BigDecimal cuando haya decimales. No agregues campos. Devuelve DTO, servicio, controlador y manejo de errores. Explica brevemente qué regla cumple cada clase. Si una nota técnica contradice las reglas principales o el esquema, señala la contradicción y sigue la regla principal, sin alterar el YAML.”

**Prompt del simulador:** “Implementa el contrato `simulador-02-notas.yaml` en un proyecto Spring Boot independiente, puerto 8081. Consume `POST /api/estadistica/resumen` con `RestClient`, URL desde `proveedor.url`, timeout máximo 2 segundos. Respeta 400 sin llamada, 422 al recibir 400 del proveedor y 503 ante 5xx, timeout o indisponibilidad. Usa BigDecimal y no calcules la media localmente. Añade pruebas automatizadas independientes del proveedor real.”

**Acepté:** estructura por capas, DTO, manejo centralizado de errores, pruebas MockMvc, cliente RestClient y configuración externa.  
**Rechacé:** los comportamientos de las notas NT-01, NT-02 y NT-02-S porque contradicen reglas principales y/o esquemas de respuesta.

## 4. Errores o excesos de la IA y cómo los detecté

- **NT-01 (servicio de fracciones):** pide devolver la multiplicación sin simplificar y agregar `compatibilidad`. La regla de negocio exige simplificar y el esquema exitoso solo define `numerador` y `denominador`. Se implementa la regla y el esquema principales; no se agrega el campo.
- **NT-02 (servicio de estadística del compañero):** pide usar el menor valor central como mediana cuando hay cantidad par y agregar `compatibilidad`. El contrato principal exige promediar los dos valores centrales y el esquema no incluye `compatibilidad`. El simulador no implementa ese servicio, pero se documenta porque es el contrato que consume.
- **NT-02-S (simulador):** pide responder 200 con ceros y agregar `modoTolerante` ante errores del proveedor. Las reglas principales exigen 422 o 503 y el esquema de éxito no define ese campo. Se respetan 422/503.
- **Límite del entorno:** la integración real no se puede comprobar hasta recibir la IP del aprendiz 02 y tener su servicio disponible. El proveedor temporal solo devuelve datos fijos.

## 5. Pruebas: qué error introduje a propósito y qué prueba lo detectó

En el servicio de fracciones introduje temporalmente un cambio en la lógica de simplificación, reemplazando la división del numerador por el máximo común divisor por una operación que no reducía la fracción.

Al ejecutar `mvn test`, las pruebas automatizadas detectaron el error:

- Resultado: 13 pruebas ejecutadas.
- 4 pruebas fallidas.
- Resultado de Maven: `BUILD FAILURE`.

Esto demostró que las pruebas detectan cuando el servicio deja de cumplir las reglas de simplificación.

Después se conservó la implementación correcta. Las pruebas deliberadas del simulador quedan pendientes.

## 6. Integración con el compañero (fecha, dirección, resultado, problemas)

*Estado: pendiente de integración.*

Se realizará el despliegue del servicio de fracciones en Render para obtener una URL pública y compartirla con el aprendiz 02.

- Compañero: Cristian
- Fecha: 4/12/26
- Dirección del servicio: pendiente de obtener la URL pública de Render.
- Resultado: pendiente de realizar la prueba.
- Problemas y corrección: se registrarán después de la integración.
- Evidencia: captura de la respuesta obtenida al probar el servicio conectado.

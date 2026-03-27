# CLAUDE.md — odonto.microservice

## Instrucciones para Claude

Mantener este archivo actualizado. Ante cualquier cambio de convención, regla de negocio, patrón, decisión técnica o incorporación de nuevas entidades/sprints:
- **Reemplazar** la información vieja por la nueva (no acumular duplicados).
- **Agregar** secciones nuevas si el cambio no encaja en ninguna existente.
- No esperar a que el usuario lo pida explícitamente — actualizar en el momento en que el cambio ocurre.

## Stack

- Java 17, Spring Boot 4.0.4, Maven
- H2 in-memory (`jdbc:h2:mem:~/clinicaOdontologica`, `ddl-auto: create-drop`)
- Spring Data JPA + Hibernate
- Lombok, MapStruct 1.5.5, Log4j 1.2.17
- JUnit 5 + Mockito
- Package base: `com.odonto.microservice`

---

## Arquitectura y patrones

Arquitectura en capas estricta: **Controller → Service → Repository → Entity**

- **Controller**: recibe y devuelve DTOs. Usa `ResponseEntity<T>` siempre. Aplica `@Valid` en `@RequestBody`.
- **Service**: lógica de negocio y reglas. Trabaja con entidades, no con DTOs.
- **Repository**: extiende `JpaRepository`. Solo queries custom adicionales.
- **Entity**: anotaciones JPA. Sin lógica de negocio.
- **DTO**: `RequestDTO` (entrada + validaciones Bean Validation) y `ResponseDTO` (salida limpia). Nunca exponer la entidad directamente.
- **Mapper**: MapStruct con `@Mapper(componentModel = "spring")`. Nunca hacer mapeos manuales.

---

## Convenciones de código

- Nombres de clases y métodos en **inglés**. Mensajes de error al usuario en **español**.
- Lombok en todas las entidades y DTOs (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`).
- Inyección por constructor, nunca `@Autowired` en campo.
- Excepciones custom con `@ResponseStatus` en la clase. Factory methods estáticos: `NotFoundException.byId(id)`, `NotFoundException.byField(value)`.

---

## HTTP Status codes

| Situación | Código |
|-----------|--------|
| POST exitoso | 201 Created |
| GET / PUT / PATCH exitosos | 200 OK |
| DELETE exitoso | 204 No Content |
| Validación fallida | 400 Bad Request |
| Recurso no encontrado | 404 Not Found |
| Duplicado (DNI, matrícula) | 409 Conflict |

---

## Reglas de negocio

### Paciente
- `cardId` (DNI) debe ser único. Duplicado → `PatientAlreadyExistsException` (409).
- `cardId` formato: 7 u 8 dígitos (`@Pattern(regexp = "\\d{7,8}")`).
- `entryDate` no puede ser fecha futura (`@PastOrPresent`).
- Relación OneToOne con `Address`, `CascadeType.ALL`.

### Odontólogo (Sprint 3)
- `registration` (matrícula) debe ser única. Duplicado → `DentistAlreadyExistsException` (409).
- Campos requeridos: `name`, `lastName`, `registration`, `phone`, `email`, `specialties`.
- `specialties` es `List<DentistSpecialty>` (enum), mínimo una especialidad (`@NotEmpty`).
- Buscar por matrícula: `GET /dentists/registration/{registration}`.
- Campos del modelo: `id`, `name`, `lastName`, `registration`, `phone`, `email`, `specialties`.

### Turnos (Sprint futuro)
- Vincula Paciente + Odontólogo + fecha/hora.
- No puede haber dos turnos para el mismo odontólogo en el mismo horario.

---

## Testing

- **Service tests**: Mockito puro, sin Spring Context (`@ExtendWith(MockitoExtension.class)`).
- **Controller tests**: `MockMvcBuilders.standaloneSetup(controller).setControllerAdvice(new GlobalExceptionHandler()).build()`. Incluir siempre el `GlobalExceptionHandler`.
- Cobertura mínima requerida: **70%** en service y controller.
- Casos obligatorios por entidad: creación exitosa, creación con datos inválidos (400), búsqueda por ID existente, búsqueda por ID inexistente (404), actualización, eliminación, unicidad de campo único.

---

## Logging

- Usar Log4j con niveles: `INFO` para operaciones exitosas, `ERROR` para fallos, `DEBUG` para trazabilidad.
- Registrar: operaciones CRUD realizadas, errores y validaciones fallidas.
- `LoggingConfig.java` existe pero está vacío — pendiente implementar.

---

## Deuda técnica conocida

- `LoggingConfig.java` vacío — logging no implementado.
- En Spring Boot 4.x, `ObjectMapper` se importa desde `tools.jackson.databind.ObjectMapper` (no desde `com.fasterxml.jackson.databind`).

---

## Estado por sprint

- **Sprint 2 (Pacientes)**: completo. Endpoints en `/patients`.
- **Sprint 3 (Odontólogos)**: completo. Endpoints en `/dentists`.
- **Sprint 4 (Turnos)**: pendiente.

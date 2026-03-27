# Clínica Odontológica "Sonrisa Feliz" — API REST

Sistema de gestión para la clínica odontológica. Desarrollado con Spring Boot, JPA/Hibernate y H2.

---

## Cómo correr la aplicación

```bash
./mvnw spring-boot:run
```

La aplicación levanta en `http://localhost:8080`.

---

## Herramientas de desarrollo

| Herramienta | URL |
|-------------|-----|
| H2 Console | `http://localhost:8080/h2-console` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |

**Credenciales H2:**
- JDBC URL: `jdbc:h2:mem:~/clinicaOdontologica`
- Usuario: `sa`
- Contraseña: `sa`

---

## API de Pacientes

Base URL: `/patients`

### Crear paciente
```
POST /patients
```
```json
{
  "name": "Juan",
  "lastName": "Perez",
  "cardId": "12345678",
  "entryDate": "2024-01-15",
  "phone": "1123456789",
  "email": "juan@mail.com",
  "address": {
    "street": "Avenida Siempreviva",
    "number": "123",
    "location": "Springfield",
    "province": "Missouri",
    "postalCode": "1234"
  }
}
```
Respuesta: `201 Created`

---

### Listar todos los pacientes
```
GET /patients
```
Respuesta: `200 OK` — array de pacientes

---

### Buscar paciente por ID
```
GET /patients/{id}
```
Respuesta: `200 OK` o `404 Not Found`

---

### Buscar paciente por DNI
```
GET /patients/card/{cardId}
```
Respuesta: `200 OK` o `404 Not Found`

---

### Actualizar paciente completo
```
PUT /patients/{id}
```
Body: mismo formato que POST
Respuesta: `200 OK` o `404 Not Found`

---

### Actualizar paciente parcialmente
```
PATCH /patients/{id}
```
Body: solo los campos a modificar
Respuesta: `200 OK` o `404 Not Found`

---

### Eliminar paciente
```
DELETE /patients/{id}
```
Respuesta: `204 No Content` o `404 Not Found`

---

## Códigos de respuesta

| Código | Significado |
|--------|-------------|
| 200 | OK |
| 201 | Creado exitosamente |
| 204 | Eliminado exitosamente |
| 400 | Datos inválidos |
| 404 | Recurso no encontrado |
| 409 | DNI ya registrado |
# tp-microservice

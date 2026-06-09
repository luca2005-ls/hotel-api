# Corrección — Sistema de gestión de un hotel — luca2005-ls

### https://github.com/luca2005-ls/hotel-api.git

---

### 1. Estructura
- **Estado:** CORRECTO
- **Evidencia:** Arquitectura en capas completa con paquetes `com.hotel.hotel_api.model`, `com.hotel.hotel_api.repository`, `com.hotel.hotel_api.services`, `com.hotel.hotel_api.controller`, `com.hotel.hotel_api.exception`. Ambos controllers tienen endpoints implementados. `GlobalExceptionHandler` tiene `@RestControllerAdvice`. La única diferencia menor con el enunciado es que el paquete del service es `services` (plural) en lugar de `service`, y no existe clase `HotelApplication` en la raíz del paquete base (hay `HotelApiApplication`), pero esto no afecta la funcionalidad.

---

### 2. Entidades
- **Estado:** INCORRECTO
- **Evidencia:** `Habitacion` y `Reserva` tienen mapeo JPA correcto con `@Entity`, `@Table`, `@Column` y relación `@ManyToOne`. Sin embargo, ninguna de las dos entidades tiene anotaciones de validación (`@NotBlank`, `@NotNull`, `@Positive`). Esto se evalúa con más detalle en el ítem 11, pero también es relevante para la entidad.
- **Código:** (`src/main/java/com/hotel/hotel_api/model/Habitacion.java`)
  ```java
  @Column(nullable = false)
  private Integer numero;

  @Column(nullable = false, length = 50)
  private String tipo;

  @Column(name = "precio_por_noche", nullable = false)
  private Double precioPorNoche;
  ```
- **Detalle:** Los campos no tienen `@NotNull`, `@NotBlank` ni `@Positive`. Solo tienen restricciones a nivel de base de datos (`nullable = false`). El enunciado pide que el número y el precio sean mayores a cero, y que nombre y email del huésped no estén vacíos, con respuesta HTTP 400 si falla la validación.

---

### 3. HabitacionRepository
- **Estado:** CORRECTO
- **Evidencia:** `HabitacionRepository` usa `@Query` JPQL con parámetros opcionales: `(:tipo IS NULL OR h.tipo = :tipo) AND (:disponible IS NULL OR h.disponible = :disponible)`. Ambos parámetros son de tipo `Boolean`/`String` (objetos), por lo que `null` funciona correctamente como "sin filtro".

---

### 4. ReservaRepository
- **Estado:** CORRECTO
- **Evidencia:** `ReservaRepository` tiene `findByHabitacionId(Long habitacionId)` para obtener reservas por habitación, y `filtrarReservas` con `@Query` JPQL usando `JOIN r.habitacion h` y tres parámetros opcionales (`estado`, `tipo`, `fechaDesde`) con `IS NULL OR` y `>=` para la fecha.

---

### 5. Service
- **Estado:** INCORRECTO
- **Evidencia:** El Service implementa todos los métodos pedidos. Sin embargo, `eliminarHabitacion` lanza `RuntimeException` (no una excepción custom de conflicto) cuando hay reservas activas. El `GlobalExceptionHandler` detecta el tipo de código HTTP a partir del texto del mensaje de la excepción, lo que es frágil pero funciona para este caso específico.

  El problema real está en `buscarReservas`: cuando los tres filtros son `null`, se llama a `filtrarReservas(null, null, null)` correctamente porque la query JPQL maneja `null`. Esto es correcto.

  Un problema menor: `registrarReserva` recibe `(Long habitacionId, Reserva reserva)` en el Service, pero el controller extrae el ID de `reserva.getHabitacion().getId()`. Si el JSON no incluye el campo `habitacion` con `id`, esto lanzará `NullPointerException` en el controller antes de llegar al service.
- **Código:** (`src/main/java/com/hotel/hotel_api/controller/ReservaController.java`)
  ```java
  @PostMapping("/reservas")
  public ResponseEntity<Reserva> crearReserva(@RequestBody Reserva reserva) {
      Long habitacionId = reserva.getHabitacion().getId();
      Reserva nuevaReserva = hotelService.registrarReserva(habitacionId, reserva);
      return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReserva);
  }
  ```
- **Detalle:** Si el cliente envía el cuerpo de la reserva sin el campo `habitacion.id` (por ejemplo, con un campo `habitacionId` de nivel superior), el acceso a `reserva.getHabitacion().getId()` lanzará `NullPointerException`. El enunciado indica que "el cuerpo debe incluir `habitacionId`" — lo habitual es enviarlo como campo simple, no anidado.

---

### 6. Filtros
- **Estado:** CORRECTO
- **Evidencia:** Los filtros de habitaciones y reservas funcionan correctamente con JPQL y parámetros opcionales. Los controllers exponen los parámetros con `@RequestParam(required = false)`.

---

### 7. Validación al eliminar habitación
- **Estado:** CORRECTO
- **Evidencia:** `eliminarHabitacion` obtiene reservas con `findByHabitacionId(id)`, itera y verifica si hay alguna `CONFIRMADA` o `PENDIENTE`, lanzando `RuntimeException` si las hay. El mensaje incluye "Conflicto" (con mayúscula), lo que activa el handler de 409 en el `GlobalExceptionHandler`.

---

### 8. Reporte
- **Estado:** CORRECTO
- **Evidencia:** `reportePorTipo` agrupa habitaciones por tipo, luego para cada tipo filtra las reservas, calcula `cantidadReservas`, `ingresosTotales` (suma de `totalPagado`) y `precioPromedio` (promedio de `precioPorNoche` de las habitaciones de ese tipo). El endpoint `GET /reporte/tipos` está mapeado en `ReservaController`.

---

### 9. Códigos HTTP
- **Estado:** INCORRECTO
- **Evidencia:** POST habitaciones devuelve 201 (correcto). POST reservas devuelve 201 (correcto). DELETE habitaciones y reservas devuelven 204 (correcto). PATCH cancelar devuelve 200 (correcto). Para 404 y 409, el `GlobalExceptionHandler` detecta el código según el texto del mensaje, lo que es frágil: si el mensaje no contiene exactamente "no encontrada" (en minúsculas), puede no mapear a 404.
- **Código:** (`src/main/java/com/hotel/hotel_api/exception/GlobalExceptionHandler.java`)
  ```java
  if (ex.getMessage().toLowerCase().contains("no encontrada")) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
  }
  else if (ex.getMessage().toLowerCase().contains("conflicto")) {
      return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
  }
  return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
  ```
- **Detalle:** Este mecanismo es frágil. El mensaje "Error: Habitación no encontrada con ID: X" contiene "no encontrada" — devuelve 404. El mensaje de conflicto contiene "Conflicto" — devuelve 409. Funciona para los escenarios del enunciado, pero si algún mensaje cambia o hay un error inesperado, devuelve 400 en lugar de 500. No es la forma correcta de manejar excepciones; se deberían usar excepciones custom con handlers por tipo.

---

### 10. Errores — manejador global
- **Estado:** INCORRECTO
- **Evidencia:** `GlobalExceptionHandler` tiene `@RestControllerAdvice` y un único handler para `RuntimeException` que discrimina el código HTTP según el contenido del mensaje. No maneja `MethodArgumentNotValidException` para devolver 400 en caso de fallo de validación de Bean Validation.
- **Código:** (`src/main/java/com/hotel/hotel_api/exception/GlobalExceptionHandler.java`)
  ```java
  @ExceptionHandler(RuntimeException.class)
  public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
      ...
      if (ex.getMessage().toLowerCase().contains("no encontrada")) {
          return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
      }
      else if (ex.getMessage().toLowerCase().contains("conflicto")) {
          return ResponseEntity.status(HttpStatus.CONFLICT).body(respuesta);
      }
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(respuesta);
  }
  ```
- **Detalle:** No hay handler para `MethodArgumentNotValidException`. Como las entidades no tienen anotaciones de validación, este caso no se activa de todas formas, pero la ausencia del handler es un problema de diseño. Además, el mecanismo basado en texto del mensaje para discriminar 404/409 es incorrecto conceptualmente.

---

### 11. Validaciones
- **Estado:** INCORRECTO
- **Evidencia:** Las entidades `Habitacion` y `Reserva` no tienen anotaciones de Bean Validation (`@NotBlank`, `@NotNull`, `@Positive`). Los controllers tampoco usan `@Valid` en los `@RequestBody`.
- **Código:** (`src/main/java/com/hotel/hotel_api/controller/HabitacionController.java`)
  ```java
  @PostMapping
  public ResponseEntity<Habitacion> crearHabitacion(@RequestBody Habitacion habitacion) {
      Habitacion nuevaHabitacion = hotelService.registrarHabitacion(habitacion);
      return ResponseEntity.status(HttpStatus.CREATED).body(nuevaHabitacion);
  }
  ```
- **Detalle:** El enunciado exige validar que número y precio sean mayores a cero, y que nombre y email del huésped no estén vacíos. Si se envía un JSON con `numero: 0` o `nombreHuesped: ""`, se persistirá sin error. No se devuelve HTTP 400.

---

### 12. Tests
- **Estado:** CORRECTO
- **Evidencia:** `HotelServiceTest` usa `@ExtendWith(MockitoExtension.class)` con `@Mock` en ambos repositorios y `@InjectMocks` en `HotelService`. Cubre 14 tests: `registrarHabitacion`, `buscarHabitacionPorId` (existe y no existe), `listarHabitaciones`, `actualizarHabitacion`, `eliminarHabitacion` (con reservas activas → excepción, sin reservas → éxito), `registrarReserva`, `buscarReservaPorId`, `buscarReservasPorHabitacion`, `buscarReservas`, `cancelarReserva`, `eliminarReserva`, `reportePorTipo`. El caso de eliminar habitación con reservas activas está explícitamente cubierto.

  Un detalle menor: el test `cancelarReserva_DeberiaCambiarEstadoACancelada` verifica que el estado sea `"CANCELADA"`, pero el mock del `reservaRepository.save` devuelve `reservaMock` que todavía tiene estado `"CONFIRMADA"` (no fue actualizado en el mock). El resultado del test es exitoso solo porque `cancelarReserva` modifica el objeto en memoria antes de llamar a `save`, y el test verifica el valor del objeto devuelto. Funciona pero podría ser más explícito.

---

### Resumen breve
- **Cumple:** Estructura de capas completa, repositorios con filtros opcionales correctos, validación al eliminar habitación, reporte implementado, endpoints correctos, tests unitarios con Mockito cubriendo caminos exitosos y de error.
- **No cumple:**
  - Entidades sin anotaciones de validación Bean Validation; controllers sin `@Valid`.
  - Validaciones: no se devuelve 400 ante campos inválidos.
  - Manejador global: discriminación de códigos HTTP por texto del mensaje (frágil); sin handler para `MethodArgumentNotValidException`.
  - Service/Controller: el body de la reserva debe incluir `habitacion.id` anidado, lo que puede generar NPE si el cliente envía `habitacionId` como campo directo.

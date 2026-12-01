# Estrategia CRUD, Cambios en Relaciones/Entidades y Excepciones — PD6

## 1. Estrategia para la División de Operaciones CRUD con `PAGOS`
* **`CrudGenerico` (Clase abstracta base):** Centraliza la conexión JDBC (`ConexionBD`), la validación de tablas permitidas (incluyendo `pagos`), la parametrización segura con `PreparedStatement`, la lectura genérica con `Mapeador<T>` y la eliminación por ID (`eliminarPorId`).
* **`Query` (Especialización y transacciones):** Hereda de `CrudGenerico` y concentra las operaciones propias de `pagos`: `registrarPagoParcial(Pago)` (dentro de transacción con `commit`/`rollback` para validar saldo y fecha límite, insertar el abono y actualizar `estado_pago` de `reservaciones`), `obtenerPagosPorMes(String)`, `obtenerPagosPorReservacionYEditorial(String, String)`, `obtenerTotalPagadoReservacion(String)` y `eliminarPago(String)`.
* **`FeriaControlador` y `VistaConsola`:** `FeriaControlador` expone los métodos de pagos y captura excepciones traducidas en mensajes claros; `VistaConsola` y `FormatoConsola` presentan los menús y tablas de pagos.

## 2. Cambios en Entidades y Relaciones
* **Nueva entidad `Pago` (`pagos`):** Asociada mediante llave foránea `id_reservacion -> reservaciones.id` (relación **1 a muchos** `RESERVACIONES ||--o{ PAGOS`, ya que una reservación puede recibir múltiples abonos parciales antes de su fecha límite).
* **Actualización en `Reservacion` (`reservaciones`):** Se agrega el campo `fecha_limite` y el estado de pago admite `Pendiente`, `Parcial` y `Pagado` según el acumulado de abonos.

## 3. Excepciones Consideradas en el Paquete `excepciones`
* **Ubicación:** Paquete `excepciones` (`codigo/excepciones/`):
  * `OperacionDominioException` (excepción base del dominio, extiende `Exception`).
  * `PagoExcedidoException` (extiende `OperacionDominioException`).
  * `FechaLimiteExcedidaException` (extiende `OperacionDominioException`).
* **Dónde se colocan y qué argumentos las disparan:**
  * Se lanzan en `Query.registrarPagoParcial(Pago)` cuando:
    1. `pago.getMonto() <= 0` o no existe la reservación (`OperacionDominioException`).
    2. El monto del pago supera el saldo pendiente de la reservación o la reservación ya está liquidada (`PagoExcedidoException`).
    3. `LocalDate.parse(pago.getFechaPago())` es posterior a `LocalDate.parse(res.getFechaLimite())` (`FechaLimiteExcedidaException`).
  * Se capturan en `FeriaControlador.registrarPago(Pago)` (y las excepciones SQL en los demás métodos del controlador) para informar el motivo sin detener la aplicación.

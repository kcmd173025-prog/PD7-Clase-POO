# Requisitos Funcionales — PD6 (Pagos Parciales de Reservaciones)

## 1. Propósito
Incorporar la gestión de **pagos parciales (abonos)** asociados a las reservaciones de stands de cada editorial, respetando la fecha límite de pago y el costo total de la reservación.

## 2. Requisitos Funcionales
* **RF-01 (Fecha límite y saldo en reservación):** Cada reservación registra una `fecha_limite` para cubrir el costo total del stand asignado, manteniendo el control del estado de pago (`Pendiente`, `Parcial` o `Pagado`).
* **RF-02 (Registro de pagos parciales por reservación y editorial):** Permitir registrar abonos parciales (`id`, `id_reservacion`, `monto`, `fecha_pago`, `metodo_pago`) sobre una reservación existente, validando que el monto sea positivo, que no supere el saldo pendiente y que la fecha de pago no exceda la `fecha_limite`. Al completarse el total, el estado de pago cambia automáticamente a `Pagado` (o `Parcial` si aún queda saldo).
* **RF-03 (Consulta de pagos por mes):** Permitir listar todos los pagos realizados en un mes específico (`YYYY-MM`).
* **RF-04 (Consulta de pagos por reservación y editorial):** Permitir listar los pagos realizados para una reservación de una editorial en específico, mostrando monto abonado y saldo pendiente.
* **RF-05 (Consola y `Main`):** El punto de entrada `Main` debe demostrar la conexión a la base de datos y las operaciones de `Stand`, `Editorial`, `Reservacion` y `Pago` antes de iniciar el menú interactivo.

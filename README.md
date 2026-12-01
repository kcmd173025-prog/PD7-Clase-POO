[Readme PD7.md](https://github.com/user-attachments/files/35695121/Readme.PD7.md)
# Implementación de Listas de Editoriales: Pagos Cubiertos y Pagos Pendientes

Se implemento las funciones de poder ver las listas de las editoriales que ya cubrieron y ademas de las que estan en estado reservado.

## 1. Estados

Cada **`Reservacion`** maneja un estado financiero (`estado_pago`) que se actualiza automáticamente conforme se registran abonos en la entidad **`Pago`**:

* **`Pendiente`**: Estado inicial cuando se crea la reservación y aún no existen abonos (`$0.00`).
* **`Parcial`**: Estado intermedio cuando ya se registró al menos un abono, pero el monto acumulado todavía es menor al costo total del stand.
* **`Pagado`**: Estado final cuando la suma de los abonos cubre el costo total del stand dentro o antes de la fecha límite.

El saldo por cubrir de cualquier reservación se determina comparando el costo del stand contra la suma total de sus pagos registrados:

$$\text{Saldo Pendiente} = \max(0.0,\ \text{Costo Total} - \text{Total Abonado})$$

## 2. Funcionamiento por Capas

La generación de ambas listas se reparte entre las tres capas del sistema:

### A. Capa de Modelo y Acceso a Datos (`bd/Query.java` y `bd/CrudGenerico.java`)
* **Vinculación de entidades:** Relaciona la información de **Editoriales**, **Reservaciones**, **Stands** y **Pagos** para consolidar en un solo resultado los datos de la editorial, el costo del stand, la fecha límite y el total abonado.
* **Filtrado de pagos pendientes (`obtenerAlertasAdminPagosPendientes`):** Selecciona únicamente las reservaciones cuyo estado sea distinto de `Pagado` (`Pendiente` o `Parcial`), calcula su saldo restante y las ordena priorizando las fechas límite más próximas.
* **Consulta de pagos cubiertos e historial:** Permite identificar las reservaciones ya liquidadas (`estado_pago = Pagado`) y listar los abonos realizados por editorial/reservación (`obtenerPagosPorReservacionYEditorial`) o por mes (`obtenerPagosPorMes`).
* **Materialización de objetos:** A través de los mecanismos genéricos de `CrudGenerico`, cada registro recuperado de la base de datos se transforma en instancias de las clases de dominio (`Pago`, `Reservacion`) o en resúmenes listos para su consulta.

### B. Capa de Controlador (`controlador/FeriaControlador.java`)
* Actúa como intermediario entre la interfaz y la base de datos mediante métodos dedicados (`obtenerAlertasPagosPendientes`, `listarReservacionesPorEditorial`, `listarPagosDeReservacionYEditorial`, `listarPagosPorMes`).
* Gestiona las excepciones de acceso a datos para garantizar que el sistema siempre entregue listas válidas sin interrumpir la ejecución.

### C. Capa de Vista (`vista/VistaConsola.java` y `vista/FormatoConsola.java`)
* **Vista de Administrador:** Presenta la sección de alertas con el detalle completo de las editoriales con saldo pendiente (editorial, contacto, folio completo `RES-XXXX`, stand, fecha límite, total, abonado y saldo), además del listado general de reservaciones y pagos realizados donde se distinguen las cuentas cubiertas (`Pagado`).
* **Vista de Editorial:** Muestra una vista limpia (sin prefijos internos como `RES-`, mostrando únicamente el número de reservación) donde cada editorial consulta sus reservaciones liquidadas, su historial de abonos y el saldo pendiente antes de su fecha límite.

## 3. Resumen del Flujo

```text
[VistaConsola / FormatoConsola]
        │  1. Solicita lista de pendientes, reservaciones o pagos
        ▼
[FeriaControlador]
        │  2. Coordina la consulta y maneja errores de conexión
        ▼
[Query / CrudGenerico]
        │  3. Cruza editoriales, reservaciones, stands y suma de pagos
        │  4. Filtra por estado y materializa los objetos
        ▼
[VistaConsola / FormatoConsola]
           5. Imprime los listados adaptados al rol (Admin / Editorial)
```

# Requisitos No Funcionales — PD6

* **RNF-01 (Integridad transaccional):** El registro de cada pago parcial y la actualización del estado de pago de la reservación (`Pendiente` / `Parcial` / `Pagado`) se ejecutan dentro de una transacción JDBC (`commit` / `rollback`).
* **RNF-02 (Excepciones de dominio explícitas):** Las violaciones a reglas de negocio de pagos se modelan mediante excepciones personalizadas en el paquete `excepciones` (`OperacionDominioException`, `PagoExcedidoException`, `FechaLimiteExcedidaException`) y se manejan con `try-catch` sin interrumpir la ejecución.
* **RNF-03 (Arquitectura MVC + BD):** Se mantiene la separación en paquetes (`modelo`, `excepciones`, `bd`, `controlador`, `vista` y `Main`), reutilizando `CrudGenerico` para las operaciones genéricas y `Query` para las consultas y transacciones específicas.

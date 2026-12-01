# Diagrama de Clases — PD6 (Incluyendo PAGOS y EXCEPCIONES)

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class VistaConsola {
        -FeriaControlador controlador
        -FormatoConsola ui
        +iniciar() void
        +ejecutarPruebasDeConflictos() void
    }

    class FormatoConsola {
        +mostrarStandsEnCuadro(List~Stand~, String) void
        +mostrarEditoriales(List~Editorial~) void
        +mostrarReservaciones(List~Reservacion~, String) void
        +mostrarPagos(List~Pago~, String) void
        +mostrarNotificaciones(List~Notificacion~, String) void
    }

    class FeriaControlador {
        -Query query
        +registrarPago(Pago) boolean
        +listarTodosLosPagos() List~Pago~
        +listarPagosPorMes(String) List~Pago~
        +listarPagosDeReservacionYEditorial(String, String) List~Pago~
        +consultarTotalPagadoReservacion(String) double
        +eliminarPago(String) boolean
    }

    class CrudGenerico {
        <<abstract>>
        #ConexionBD conexionBD
        #ejecutarEscritura(...) int
        #consultarLista(...) List~T~
        #consultarUno(...) T
        #eliminarPorId(...) void
    }

    class Query {
        +registrarPagoParcial(Pago) void
        +obtenerTodosLosPagos() List~Pago~
        +obtenerPagosPorMes(String) List~Pago~
        +obtenerPagosPorReservacionYEditorial(String, String) List~Pago~
        +obtenerTotalPagadoReservacion(String) double
        +eliminarPago(String) void
    }

    class ConexionBD {
        +getConnection() Connection
    }

    class Pago {
        -String id
        -String idReservacion
        -double monto
        -String fechaPago
        -String metodoPago
    }

    class Reservacion {
        -String id
        -String idStand
        -String idEditorial
        -String fecha
        -String fechaLimite
        -String estadoPago
    }

    class OperacionDominioException {
        <<Exception>>
    }

    class PagoExcedidoException
    class FechaLimiteExcedidaException

    Main --> FeriaControlador
    Main --> VistaConsola
    VistaConsola --> FeriaControlador
    VistaConsola --> FormatoConsola
    FeriaControlador --> Query
    Query --|> CrudGenerico
    CrudGenerico --> ConexionBD
    Query ..> Pago : persiste/consulta
    Query ..> Reservacion : actualiza estado
    Query ..> PagoExcedidoException : lanza
    Query ..> FechaLimiteExcedidaException : lanza
    PagoExcedidoException --|> OperacionDominioException
    FechaLimiteExcedidaException --|> OperacionDominioException
    FeriaControlador ..> OperacionDominioException : captura
```

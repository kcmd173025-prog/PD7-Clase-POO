package vista;

import controlador.FeriaControlador;
import java.util.List;
import java.util.Scanner;
import modelo.Editorial;
import modelo.Notificacion;
import modelo.Pago;
import modelo.Reservacion;
import modelo.Stand;

public class VistaConsola {
    private final FeriaControlador controlador;
    private final FormatoConsola ui;

    public VistaConsola(FeriaControlador controlador) {
        this.controlador = controlador;
        this.ui = new FormatoConsola(new Scanner(System.in));
    }

    public void iniciar() {
        if (!controlador.iniciarBaseDeDatos()) {
            System.out.println("Verifica tu conexion a internet o tus credenciales en ConexionBD.java.");
            return;
        }

        int opcion = -1;
        while (opcion != 0) {
            System.out.println("\n=============================================================================");
            System.out.println("   FERIA DEL LIBRO - PAGINA PRINCIPAL");
            System.out.println("=============================================================================");
            ui.mostrarStandsEnCuadro(controlador.listarStands(), "STANDS");

            System.out.println("1. Menu administrador");
            System.out.println("2. Crear nueva Editorial");
            System.out.println("3. Iniciar sesion con una Editorial existente");
            System.out.println("0. Salir");

            opcion = ui.leerEntero("Selecciona una opcion: ");
            switch (opcion) {
                case 1 -> menuAdministrador();
                case 2 -> crearEditorialYEntrar();
                case 3 -> iniciarSesionEditorialExistente();
                case 0 -> System.out.println("Cerrando conexion y saliendo del sistema...");
                default -> System.out.println("Opcion no valida.");
            }
        }
    }

    private void menuAdministrador() {
        int op = -1;
        while (op != 0) {
            System.out.println("\n-----------------------------------------------------------------------------");
            System.out.println("  MENU ADMINISTRADOR");
            System.out.println("-----------------------------------------------------------------------------");
            System.out.println("1. Ejecutar suite");
            System.out.println("2. Ver Editoriales");
            System.out.println("3. Ver reservas, pagos y notificaciones");
            System.out.println("4. Configuracion");
            System.out.println("0. Volver a la pagina principal");

            op = ui.leerEntero("Opcion Administrador: ");
            switch (op) {
                case 1 -> ejecutarPruebasDeConflictos();
                case 2 -> ui.mostrarEditoriales(controlador.listarEditoriales());
                case 3 -> verReservasPagosYNotificacionesAdmin();
                case 4 -> menuConfiguracion();
                case 0 -> { }
                default -> System.out.println("Opcion no valida.");
            }
        }
    }

    private void verReservasPagosYNotificacionesAdmin() {
        ui.mostrarReservaciones(controlador.listarReservaciones(), "RESERVACIONES REGISTRADAS", true);
        ui.mostrarPagos(controlador.listarTodosLosPagos(), "TODOS LOS PAGOS REGISTRADOS", true);
        System.out.println("\n=============================================================================");
        System.out.println("  NOTIFICACIONES DE ADMINISTRADOR");
        System.out.println("=============================================================================");
        List<String> alertasPago = controlador.listarAlertasAdminPagosPendientes();
        if (alertasPago.isEmpty()) {
            System.out.println("[OK] Sin adeudos: todas las editoriales han cubierto el total de su reservacion.");
            return;
        }
        for (int i = 0; i < alertasPago.size(); i++) {
            System.out.println((i + 1) + ". " + alertasPago.get(i));
        }
    }

    private void menuConfiguracion() {
        int op = -1;
        while (op != 0) {
            System.out.println("\n-----------------------------------------------------------------------------");
            System.out.println("  CONFIGURACION");
            System.out.printf("  Tarifa global actual por m2: $%.2f%n", controlador.getCostoPorMetroCuadrado());
            System.out.println("-----------------------------------------------------------------------------");
            System.out.println("1. CRUD Stands");
            System.out.println("2. CRUD Editoriales");
            System.out.println("3. CRUD Reservaciones");
            System.out.println("4. CRUD Pagos y Reportes");
            System.out.println("5. CRUD Notificaciones a Editoriales");
            System.out.println("6. Configurar costo por metro cuadrado");
            System.out.println("0. Volver al Menu Administrador");

            op = ui.leerEntero("Opcion Configuracion: ");
            switch (op) {
                case 1 -> crudStands();
                case 2 -> crudEditoriales();
                case 3 -> crudReservaciones();
                case 4 -> crudPagosAdmin();
                case 5 -> crudNotificaciones();
                case 6 -> configurarCostoPorMetro();
                case 0 -> { }
                default -> System.out.println("Opcion no valida.");
            }
        }
    }

    private void configurarCostoPorMetro() {
        System.out.printf("%n--- CONFIGURAR COSTO POR METRO CUADRADO (Actual: $%.2f) ---%n",
                controlador.getCostoPorMetroCuadrado());
        double nuevoCostoM2 = ui.leerDouble("Nuevo costo por m2 ($): ");
        System.out.println("Recalcular costo de todos los stands existentes?");
        System.out.println("1. Si");
        System.out.println("2. No");
        int rec = ui.leerEntero("Elige opcion: ");
        controlador.actualizarCostoPorMetroCuadrado(nuevoCostoM2, rec == 1);
    }

    private String elegirEstadoStand(String estadoActual) {
        while (true) {
            System.out.println("Estado del stand" + (estadoActual != null ? " (actual: " + estadoActual + ")" : "") + ":");
            System.out.println("1. Disponible");
            System.out.println("2. Reservado");
            int op = ui.leerEntero("Elige opcion (1 o 2): ");
            if (op == 1) return "Disponible";
            if (op == 2) return "Reservado";
            System.out.println("Opcion no valida. Ingresa 1 o 2.");
        }
    }

    private void crudStands() {
        ui.mostrarStands(controlador.listarStands(), "STANDS ACTUALES");
        System.out.printf("Tarifa global por m2: $%.2f%n", controlador.getCostoPorMetroCuadrado());
        System.out.println("\n---STANDS: 1. Crear | 2. Actualizar | 3. Eliminar | 0. Cancelar ---");
        String acc = ui.pedirTexto("Elige accion: ");
        switch (acc) {
            case "1" -> {
                String id = ui.pedirTexto("ID Stand: ");
                String ubi = ui.pedirTexto("Ubicacion: ");
                double m2 = ui.leerDouble("Metros cuadrados: ");
                double costo = controlador.calcularCostoStand(m2);
                System.out.printf("Costo calculado (%.1f m2 x $%.2f): $%.2f%n",
                        m2, controlador.getCostoPorMetroCuadrado(), costo);
                controlador.registrarStand(new Stand(id, ubi, m2, costo, "Disponible"));
            }
            case "2" -> {
                String idU = ui.pedirTexto("ID del Stand a actualizar: ");
                String ubiU = ui.pedirTexto("Nueva ubicacion: ");
                double m2U = ui.leerDouble("Nuevos metros cuadrados: ");
                double costoU = controlador.calcularCostoStand(m2U);
                System.out.printf("Costo calculado (%.1f m2 x $%.2f): $%.2f%n",
                        m2U, controlador.getCostoPorMetroCuadrado(), costoU);
                controlador.actualizarStand(new Stand(idU, ubiU, m2U, costoU, elegirEstadoStand(null)));
            }
            case "3" -> controlador.eliminarStand(ui.pedirTexto("ID del Stand a eliminar: "));
            default -> System.out.println("Accion cancelada.");
        }
    }

    private void crudEditoriales() {
        ui.mostrarEditoriales(controlador.listarEditoriales());
        System.out.println("\n--- CRUD EDITORIALES: 1. Crear | 2. Actualizar | 3. Eliminar | 0. Cancelar ---");
        String acc = ui.pedirTexto("Elige accion: ");
        switch (acc) {
            case "1" -> controlador.registrarEditorial(new Editorial(
                    ui.pedirTexto("ID Editorial: "),
                    ui.pedirTexto("Nombre: "),
                    ui.pedirTexto("Pais: "),
                    ui.pedirTexto("Contacto: ")
            ));
            case "2" -> controlador.actualizarEditorial(new Editorial(
                    ui.pedirTexto("ID de la Editorial a actualizar: "),
                    ui.pedirTexto("Nuevo nombre: "),
                    ui.pedirTexto("Nuevo pais: "),
                    ui.pedirTexto("Nuevo contacto: ")
            ));
            case "3" -> controlador.eliminarEditorial(ui.pedirTexto("ID de la Editorial a eliminar: "));
            default -> System.out.println("Accion cancelada.");
        }
    }

    private void crudReservaciones() {
        ui.mostrarReservaciones(controlador.listarReservaciones(), "RESERVACIONES ACTUALES", true);
        System.out.println("\n---RESERVACIONES: 1. Crear/Rentar | 2. Actualizar | 3. Eliminar/Cancelar | 0. Cancelar ---");
        String acc = ui.pedirTexto("Elige accion: ");
        switch (acc) {
            case "1" -> {
                ui.mostrarStands(controlador.listarStandsDisponibles(), "STANDS DISPONIBLES");
                String folio = controlador.generarFolioReservacion();
                String fecha = controlador.obtenerFechaHoy();
                String limite = controlador.obtenerFechaLimitePorDefecto();
                System.out.printf("Folio generado automaticamente: %s | Fecha: %s | Limite pago: %s%n",
                        folio, fecha, limite);
                controlador.registrarReservacion(new Reservacion(
                        folio,
                        ui.pedirTexto("ID Stand a asignar: "),
                        ui.pedirTexto("ID Editorial: "),
                        fecha,
                        limite,
                        "Pendiente"
                ), true);
            }
            case "2" -> {
                String idR = ui.pedirTexto("Folio de reservacion a actualizar: ");
                Reservacion actual = controlador.buscarReservacion(idR);
                if (actual == null) {
                    System.out.println("[AVISO] No se encontro la reservacion '" + idR + "'.");
                    return;
                }
                controlador.actualizarReservacion(new Reservacion(
                        actual.getId(),
                        ui.pedirTextoOpcional("ID Stand", actual.getIdStand()),
                        ui.pedirTextoOpcional("ID Editorial", actual.getIdEditorial()),
                        actual.getFecha(),
                        ui.pedirTextoOpcional("Fecha limite (YYYY-MM-DD)", actual.getFechaLimite()),
                        ui.pedirTextoOpcional("Estado de pago (Pendiente/Parcial/Pagado)", actual.getEstadoPago())
                ));
            }
            case "3" -> controlador.eliminarReservacion(ui.pedirTexto("Folio de reservacion a eliminar: "));
            default -> System.out.println("Accion cancelada.");
        }
    }

    private void crudPagosAdmin() {
        ui.mostrarPagos(controlador.listarTodosLosPagos(), "PAGOS REGISTRADOS", true);
        System.out.println("\n---PAGOS: 1. Registrar abono | 2. Listar pagos por mes | 3. Listar pagos de reservacion y editorial | 4. Eliminar pago | 0. Volver ---");
        String acc = ui.pedirTexto("Elige accion: ");
        switch (acc) {
            case "1" -> {
                ui.mostrarReservaciones(controlador.listarReservaciones(), "RESERVACIONES", true);
                registrarAbonoParaReservacion(ui.pedirTexto("Folio de reservacion: "), true);
            }
            case "2" -> {
                String mes = ui.pedirTexto("Mes a consultar (YYYY-MM, ej. 2026-12): ");
                ui.mostrarPagos(controlador.listarPagosPorMes(mes), "PAGOS DEL MES " + mes, true);
            }
            case "3" -> {
                ui.mostrarEditoriales(controlador.listarEditoriales());
                String idEd = ui.pedirTexto("ID de la Editorial: ");
                ui.mostrarReservaciones(controlador.listarReservacionesDeEditorial(idEd), "RESERVACIONES DE EDITORIAL " + idEd, true);
                String idRes = ui.pedirTexto("Folio de la reservacion: ");
                ui.mostrarPagos(controlador.listarPagosDeReservacionYEditorial(idRes, idEd),
                        "PAGOS DE RESERVACION " + idRes + " (EDITORIAL " + idEd + ")", true);
            }
            case "4" -> controlador.eliminarPago(ui.pedirTexto("Folio del pago a eliminar: "));
            default -> System.out.println("Accion cancelada.");
        }
    }

    private void crudNotificaciones() {
        ui.mostrarNotificaciones(controlador.listarNotificaciones(), "NOTIFICACIONES ENVIADAS A EDITORIALES");
        System.out.println("\n--- NOTIFICACIONES: 1. Enviar a una | 2. Aviso general | 3. Editar | 4. Eliminar | 0. Cancelar ---");
        String acc = ui.pedirTexto("Elige accion: ");
        switch (acc) {
            case "1" -> {
                ui.mostrarEditoriales(controlador.listarEditoriales());
                controlador.enviarNotificacion(new Notificacion(
                        ui.pedirTexto("ID Notificacion: "),
                        ui.pedirTexto("ID Editorial destino: "),
                        ui.pedirTexto("Titulo del aviso: "),
                        ui.pedirTexto("Mensaje: "),
                        controlador.obtenerFechaHoy(),
                        false
                ));
            }
            case "2" -> {
                List<Editorial> todas = controlador.listarEditoriales();
                if (todas.isEmpty()) {
                    System.out.println("No hay editoriales registradas.");
                    return;
                }
                String pref = ui.pedirTexto("Prefijo de ID: ");
                String titG = ui.pedirTexto("Titulo del aviso general: ");
                String msgG = ui.pedirTexto("Mensaje para todas las editoriales: ");
                String hoy = controlador.obtenerFechaHoy();
                for (Editorial ed : todas) {
                    controlador.enviarNotificacion(new Notificacion(pref + "-" + ed.getId(), ed.getId(), titG, msgG, hoy, false));
                }
            }
            case "3" -> controlador.actualizarNotificacion(new Notificacion(
                    ui.pedirTexto("ID Notificacion a editar: "),
                    "",
                    ui.pedirTexto("Nuevo titulo: "),
                    ui.pedirTexto("Nuevo mensaje: "),
                    "",
                    Boolean.parseBoolean(ui.pedirTexto("Marcar como leida? (true/false): "))
            ));
            case "4" -> controlador.eliminarNotificacion(ui.pedirTexto("ID Notificacion a eliminar: "));
            default -> System.out.println("Accion cancelada.");
        }
    }

    private void crearEditorialYEntrar() {
        System.out.println("\n--- CREAR NUEVA EDITORIAL ---");
        Editorial nueva = new Editorial(
                ui.pedirTexto("Crea un ID para tu editorial: "),
                ui.pedirTexto("Nombre de la editorial: "),
                ui.pedirTexto("Pais de origen: "),
                ui.pedirTexto("Correo o telefono de contacto: ")
        );
        if (controlador.registrarEditorial(nueva)) {
            menuSesionEditorial(nueva);
        }
    }

    private void iniciarSesionEditorialExistente() {
        List<Editorial> lista = controlador.listarEditoriales();
        ui.mostrarEditoriales(lista);
        if (lista.isEmpty()) {
            System.out.println("No hay editoriales registradas aun. Selecciona la opcion 2 en el menu principal para crear una.");
            return;
        }
        String idBuscar = ui.pedirTexto("Ingresa el ID de tu editorial para iniciar sesion: ");
        Editorial editorialActiva = controlador.buscarEditorial(idBuscar);
        if (editorialActiva == null) {
            System.out.println("[AVISO] No se encontro ninguna editorial con el ID '" + idBuscar + "'.");
            return;
        }
        menuSesionEditorial(editorialActiva);
    }

    private void menuSesionEditorial(Editorial editorial) {
        int op = -1;
        while (op != 0) {
            int sinLeer = controlador.contarNoLeidas(editorial.getId());
            System.out.println("\n=============================================================================");
            System.out.println("  SESION EDITORIAL: " + editorial.getNombre().toUpperCase() + " [ID: " + editorial.getId() + "]");
            System.out.println("  Notificaciones sin leer: " + sinLeer);
            System.out.println("=============================================================================");
            ui.mostrarStandsEnCuadro(controlador.listarStandsDisponibles(), "STANDS DISPONIBLES PARA RENTA");

            System.out.println("1. Rentar / Reservar un stand");
            System.out.println("2. Mis reservaciones y pagos");
            System.out.println("3. Buzon de notificaciones");
            System.out.println("4. Actualizar datos de mi editorial");
            System.out.println("0. Cerrar sesion y volver a la pagina principal");

            op = ui.leerEntero("Elige una opcion: ");
            switch (op) {
                case 1 -> rentarStandEditorial(editorial);
                case 2 -> gestionarMisReservaciones(editorial);
                case 3 -> gestionarBuzonEditorial(editorial);
                case 4 -> {
                    Editorial actualizada = new Editorial(
                            editorial.getId(),
                            ui.pedirTextoOpcional("Nuevo nombre", editorial.getNombre()),
                            ui.pedirTextoOpcional("Nuevo pais", editorial.getPais()),
                            ui.pedirTextoOpcional("Nuevo contacto", editorial.getContacto())
                    );
                    if (controlador.actualizarEditorial(actualizada)) {
                        editorial = actualizada;
                    }
                }
                case 0 -> System.out.println("Sesion de editorial cerrada.");
                default -> System.out.println("Opcion no valida.");
            }
        }
    }

    private void rentarStandEditorial(Editorial editorial) {
        if (controlador.listarStandsDisponibles().isEmpty()) {
            System.out.println("Por el momento no hay stands disponibles.");
            return;
        }
        System.out.println("\n--- RENTAR STAND ---");
        String folio = controlador.generarFolioReservacion();
        String folioLimpio = controlador.formatearFolioParaEditorial(folio);
        String fechaHoy = controlador.obtenerFechaHoy();
        String fechaLimite = controlador.obtenerFechaLimitePorDefecto();
        String idStand = ui.pedirTexto("ID del Stand a rentar: ");

        System.out.printf("Folio asignado: %s | Editorial: %s | Fecha: %s | Fecha limite de pago: %s%n",
                folioLimpio, editorial.getNombre(), fechaHoy, fechaLimite);

        if (controlador.registrarReservacion(new Reservacion(
                folio, idStand, editorial.getId(), fechaHoy, fechaLimite, "Pendiente"), false)) {
            double costoTotal = controlador.consultarCostoReservacion(folio);
            System.out.printf("Costo total a cubrir antes del %s: $%.2f%n", fechaLimite, costoTotal);
            System.out.println("Deseas registrar un abono inicial ahora?");
            System.out.println("1. Si");
            System.out.println("2. No");
            if (ui.leerEntero("Elige opcion: ") == 1) {
                registrarAbonoParaReservacion(folio, false);
            }
        }
    }

    private void gestionarMisReservaciones(Editorial editorial) {
        int op = -1;
        while (op != 0) {
            List<Reservacion> misReservas = controlador.listarReservacionesDeEditorial(editorial.getId());
            System.out.println("\n=============================================================================");
            System.out.println("  MIS RESERVACIONES Y PAGOS - " + editorial.getNombre().toUpperCase());
            System.out.println("=============================================================================");
            ui.mostrarReservaciones(misReservas, "RESERVACIONES ACTIVAS", false);

            System.out.println("\n1. Registrar abono / pago");
            System.out.println("2. Ver pagos de una reservacion y saldo pendiente");
            System.out.println("3. Cambiar de stand");
            System.out.println("4. Modificar fecha limite de reservacion");
            System.out.println("5. Cancelar reservacion");
            System.out.println("0. Volver al menu de editorial");

            op = ui.leerEntero("Elige una opcion: ");
            if (op == 0) break;
            if (misReservas.isEmpty()) {
                System.out.println("No tienes reservaciones registradas.");
                continue;
            }

            switch (op) {
                case 1 -> {
                    Reservacion target = pedirReservacionPropia(misReservas, "Numero de reservacion para abonar (ej. 0001): ");
                    if (target != null) {
                        registrarAbonoParaReservacion(target.getId(), false);
                    }
                }
                case 2 -> {
                    Reservacion target = pedirReservacionPropia(misReservas, "Numero de reservacion a consultar (ej. 0001): ");
                    if (target != null) {
                        mostrarDetallePagosReservacion(target.getId(), editorial.getId());
                    }
                }
                case 3 -> {
                    ui.mostrarStandsEnCuadro(controlador.listarStandsDisponibles(), "STANDS DISPONIBLES");
                    Reservacion target = pedirReservacionPropia(misReservas, "Numero de reservacion a cambiar (ej. 0001): ");
                    if (target == null) break;
                    controlador.actualizarReservacion(new Reservacion(
                            target.getId(), ui.pedirTexto("ID del nuevo stand: "), editorial.getId(),
                            target.getFecha(), target.getFechaLimite(), target.getEstadoPago()));
                }
                case 4 -> {
                    Reservacion target = pedirReservacionPropia(misReservas, "Numero de reservacion a modificar (ej. 0001): ");
                    if (target == null) break;
                    controlador.actualizarReservacion(new Reservacion(
                            target.getId(),
                            target.getIdStand(),
                            editorial.getId(),
                            target.getFecha(),
                            ui.pedirTextoOpcional("Nueva fecha limite YYYY-MM-DD", target.getFechaLimite()),
                            target.getEstadoPago()));
                }
                case 5 -> {
                    Reservacion target = pedirReservacionPropia(misReservas, "Numero de reservacion a cancelar (ej. 0001): ");
                    if (target != null) controlador.eliminarReservacion(target.getId());
                }
                default -> System.out.println("Opcion no valida.");
            }
        }
    }

    private void registrarAbonoParaReservacion(String idReservacion, boolean mostrarPrefijo) {
        Reservacion res = controlador.buscarReservacion(idReservacion);
        if (res == null) {
            System.out.println("[AVISO] No existe la reservacion '" + idReservacion + "'.");
            return;
        }
        String folioVisible = mostrarPrefijo ? res.getId() : ui.soloDigitosFolio(res.getId());
        double costoTotal = controlador.consultarCostoReservacion(res.getId());
        double abonado = controlador.consultarTotalPagadoReservacion(res.getId());
        double saldoPendiente = Math.round(Math.max(0.0, costoTotal - abonado) * 100.0) / 100.0;

        System.out.printf("Reserva %s | Fecha limite: %s | Total: $%.2f | Abonado: $%.2f | Saldo pendiente: $%.2f%n",
                folioVisible, res.getFechaLimite(), costoTotal, abonado, saldoPendiente);

        if (saldoPendiente <= 0.0) {
            System.out.println("[AVISO] Esta reservacion ya esta totalmente pagada.");
            return;
        }

        System.out.println("\nSelecciona el tipo de pago (Metodo automatico: Transferencia | Fecha: " + controlador.obtenerFechaHoy() + "):");
        System.out.println("1. Liquidar saldo total ($" + String.format("%.2f", saldoPendiente) + ")");
        System.out.println("2. Otro monto");
        System.out.println("0. Cancelar");

        int tipoPago = ui.leerEntero("Elige opcion: ");
        double monto;
        if (tipoPago == 1) {
            monto = saldoPendiente;
        } else if (tipoPago == 2) {
            monto = ui.leerDouble("Ingresa el monto a abonar ($): ");
        } else {
            System.out.println("Operacion de pago cancelada.");
            return;
        }

        String folioPago = controlador.generarFolioPago();
        String fechaPago = controlador.obtenerFechaHoy();
        if (mostrarPrefijo) {
            System.out.printf("Folio de pago generado: %s | Fecha: %s | Metodo: Transferencia | Monto: $%.2f%n",
                    folioPago, fechaPago, monto);
        } else {
            System.out.printf("Reserva: %s | Fecha: %s | Metodo: Transferencia | Monto: $%.2f%n",
                    folioVisible, fechaPago, monto);
        }

        controlador.registrarPago(new Pago(folioPago, res.getId(), monto, fechaPago, "Transferencia"), mostrarPrefijo);
    }

    private void mostrarDetallePagosReservacion(String idReservacion, String idEditorial) {
        Reservacion res = controlador.buscarReservacion(idReservacion);
        if (res == null) {
            System.out.println("[AVISO] Reservacion no encontrada.");
            return;
        }
        String folioLimpio = ui.soloDigitosFolio(res.getId());
        double costoTotal = controlador.consultarCostoReservacion(res.getId());
        double abonado = controlador.consultarTotalPagadoReservacion(res.getId());
        double saldo = Math.max(0.0, costoTotal - abonado);

        ui.mostrarPagos(
                controlador.listarPagosDeReservacionYEditorial(res.getId(), idEditorial),
                "PAGOS REGISTRADOS EN RESERVACION " + folioLimpio,
                false
        );
        System.out.printf("Fecha limite: %s | Costo total: $%.2f | Total abonado: $%.2f | Saldo pendiente: $%.2f | Estado: %s%n",
                res.getFechaLimite(), costoTotal, abonado, saldo, res.getEstadoPago());
    }

    private Reservacion pedirReservacionPropia(List<Reservacion> lista, String etiqueta) {
        String idBuscado = ui.pedirTexto(etiqueta);
        String buscadoLimpio = ui.soloDigitosFolio(idBuscado);
        for (Reservacion r : lista) {
            if (r.getId().equalsIgnoreCase(idBuscado) || ui.soloDigitosFolio(r.getId()).equalsIgnoreCase(buscadoLimpio)) {
                return r;
            }
        }
        System.out.println("[AVISO] No se encontro la reservacion '" + idBuscado + "' en tu cuenta.");
        return null;
    }

    private void gestionarBuzonEditorial(Editorial editorial) {
        ui.mostrarNotificaciones(
                controlador.listarNotificacionesDeEditorial(editorial.getId()),
                "BUZON DE NOTIFICACIONES - " + editorial.getNombre().toUpperCase()
        );
        System.out.println("\n--- ACCIONES DE BUZON: 1. Marcar una leida | 2. Marcar todas leidas | 3. Eliminar | 0. Volver ---");
        switch (ui.pedirTexto("Elige accion: ")) {
            case "1" -> controlador.marcarComoLeida(ui.pedirTexto("ID de la notificacion a marcar como leida: "));
            case "2" -> controlador.marcarTodasComoLeidas(editorial.getId());
            case "3" -> controlador.eliminarNotificacion(ui.pedirTexto("ID de la notificacion a eliminar: "));
            default -> { }
        }
    }

    public void ejecutarPruebasDeConflictos() {
        System.out.println("\n======================================================");
        System.out.println("  SUITE DE PRUEBAS DE PAGOS, EXCEPCIONES Y TRY-CATCH");
        System.out.println("======================================================");

        System.out.println("\n[PASO 1] Creando stand de prueba, editorial de prueba y reservacion...");
        controlador.registrarStand(new Stand("99", "Zona Pruebas", 10.0, 3000.0, "Disponible"));
        controlador.registrarEditorial(new Editorial("99", "Editorial Prueba", "Mexico", "test@ed.mx"));
        controlador.registrarReservacion(new Reservacion("RES-9901", "99", "99", "2026-11-01", "2026-12-31", "Pendiente"));
        ui.mostrarStands(controlador.listarStands(), "LISTA DE STANDS TRAS CREAR STAND DE PRUEBA (99)");

        System.out.println("\n[PASO 2] Registrando abonos validos y probando reglas de excepcion...");
        controlador.registrarPago(new Pago("PAG-9901", "RES-9901", 1000.0, "2026-11-10", "Transferencia"));
        controlador.registrarPago(new Pago("PAG-9902", "RES-9901", 2000.0, "2026-11-20", "Transferencia"));
        ui.mostrarPagos(controlador.listarTodosLosPagos(), "LISTA DE PAGOS TRAS REGISTRAR ABONOS");

        System.out.println("\n[PASO 3] Probando excepciones (pago excedido, fecha limite excedida)...");
        controlador.registrarPago(new Pago("PAG-9903", "RES-9901", 500.0, "2026-11-25", "Transferencia"));
        controlador.registrarReservacion(new Reservacion("RES-9902", "01", "99", "2026-11-01", "2026-10-10", "Pendiente"));
        controlador.registrarPago(new Pago("PAG-9904", "RES-9902", 500.0, "2026-11-15", "Transferencia"));

        System.out.println("\n[PASO 4] Eliminando registros de prueba y verificando listas actualizadas...");
        controlador.eliminarReservacion("RES-9901");
        controlador.eliminarReservacion("RES-9902");
        controlador.eliminarStand("99");
        controlador.eliminarEditorial("99");

        ui.mostrarStands(controlador.listarStands(), "LISTA DE STANDS TRAS ELIMINAR STAND DE PRUEBA (99)");
        ui.mostrarPagos(controlador.listarTodosLosPagos(), "LISTA DE PAGOS TRAS ELIMINAR RESERVACIONES DE PRUEBA");
        System.out.println("[OK] Pruebas de pagos y excepciones completadas sin detener el programa.");
    }
}

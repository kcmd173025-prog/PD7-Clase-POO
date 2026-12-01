package vista;

import java.util.List;
import java.util.Scanner;
import modelo.Editorial;
import modelo.Notificacion;
import modelo.Pago;
import modelo.Reservacion;
import modelo.Stand;

public class FormatoConsola {
    private final Scanner scanner;

    public FormatoConsola(Scanner scanner) {
        this.scanner = scanner;
    }

    public String pedirTexto(String etiqueta) {
        System.out.print(etiqueta);
        return scanner.nextLine().trim();
    }

    public String pedirTextoOpcional(String etiqueta, String valorActual) {
        System.out.print(etiqueta + " (actual: " + valorActual + "): ");
        String entrada = scanner.nextLine().trim();
        return entrada.isEmpty() ? valorActual : entrada;
    }

    public int leerEntero(String etiqueta) {
        if (etiqueta != null) {
            System.out.print(etiqueta);
        }
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public double leerDouble(String etiqueta) {
        System.out.print(etiqueta);
        while (true) {
            try {
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Ingresa un valor numerico valido: ");
            }
        }
    }

    public String soloDigitosFolio(String folio) {
        if (folio == null) {
            return "";
        }
        String digitos = folio.replaceAll("\\D+", "");
        if (digitos.isEmpty()) {
            return folio;
        }
        try {
            return String.format("%04d", Integer.parseInt(digitos));
        } catch (NumberFormatException e) {
            return digitos;
        }
    }

    public void mostrarStandsEnCuadro(List<Stand> stands, String titulo) {
        System.out.println("+---------------------------------------------------------------------------+");
        System.out.printf("| %-73s |%n", titulo);
        System.out.println("+--------+--------------------------------+----------+------------+-----------+");
        System.out.printf("| %-6s | %-30s | %-8s | %-10s | %-9s |%n", "ID", "UBICACION", "M2", "COSTO", "ESTADO");
        System.out.println("+--------+--------------------------------+----------+------------+-----------+");
        if (stands.isEmpty()) {
            System.out.printf("| %-73s |%n", "(Sin stands disponibles)");
        }
        for (Stand s : stands) {
            System.out.printf("| %-6s | %-30s | %-8.1f | $%-9.2f | %-9s |%n",
                    s.getId(), s.getUbicacion(), s.getMetrosCuadrados(), s.getCosto(), s.getEstado());
        }
        System.out.println("+--------+--------------------------------+----------+------------+-----------+");
    }

    public void mostrarStands(List<Stand> stands, String titulo) {
        System.out.println("\n--- " + titulo + " ---");
        System.out.printf("%-6s | %-30s | %-8s | %-10s | %-12s%n", "ID", "UBICACION", "M2", "COSTO", "ESTADO");
        System.out.println("-----------------------------------------------------------------------------");
        if (stands.isEmpty()) {
            System.out.println("(Sin registros)");
        }
        for (Stand s : stands) {
            System.out.printf("%-6s | %-30s | %-8.1f | $%-9.2f | %-12s%n",
                    s.getId(), s.getUbicacion(), s.getMetrosCuadrados(), s.getCosto(), s.getEstado());
        }
    }

    public void mostrarEditoriales(List<Editorial> editoriales) {
        System.out.println("\n--- TABLA: EDITORIALES ---");
        System.out.printf("%-6s | %-30s | %-12s | %-22s%n", "ID", "NOMBRE", "PAIS", "CONTACTO");
        System.out.println("-----------------------------------------------------------------------------");
        if (editoriales.isEmpty()) {
            System.out.println("(Sin registros)");
        }
        for (Editorial e : editoriales) {
            System.out.printf("%-6s | %-30s | %-12s | %-22s%n",
                    e.getId(), e.getNombre(), e.getPais(), e.getContacto());
        }
    }

    public void mostrarReservaciones(List<Reservacion> reservaciones, String titulo) {
        mostrarReservaciones(reservaciones, titulo, true);
    }

    public void mostrarReservaciones(List<Reservacion> reservaciones, String titulo, boolean mostrarPrefijo) {
        System.out.println("\n--- " + titulo + " ---");
        System.out.printf("%-10s | %-8s | %-10s | %-11s | %-11s | %-10s%n",
                "FOLIO", "STAND", "EDITORIAL", "FECHA", "LIMITE", "PAGO");
        System.out.println("-----------------------------------------------------------------------------");
        if (reservaciones.isEmpty()) {
            System.out.println("(Sin registros)");
        }
        for (Reservacion r : reservaciones) {
            String folioMostrar = mostrarPrefijo ? r.getId() : soloDigitosFolio(r.getId());
            System.out.printf("%-10s | %-8s | %-10s | %-11s | %-11s | %-10s%n",
                    folioMostrar, r.getIdStand(), r.getIdEditorial(), r.getFecha(), r.getFechaLimite(), r.getEstadoPago());
        }
    }

    public void mostrarPagos(List<Pago> pagos, String titulo) {
        mostrarPagos(pagos, titulo, true);
    }

    public void mostrarPagos(List<Pago> pagos, String titulo, boolean mostrarPrefijo) {
        System.out.println("\n--- " + titulo + " ---");
        if (mostrarPrefijo) {
            System.out.printf("%-10s | %-12s | %-11s | %-11s | %-18s%n",
                    "FOLIO_PAGO", "RESERVACION", "MONTO", "FECHA_PAGO", "METODO");
        } else {
            System.out.printf("%-12s | %-11s | %-11s | %-18s%n",
                    "RESERVACION", "MONTO", "FECHA_PAGO", "METODO");
        }
        System.out.println("-----------------------------------------------------------------------------");
        if (pagos.isEmpty()) {
            System.out.println("(Sin pagos registrados)");
        }
        for (Pago p : pagos) {
            String resMostrar = mostrarPrefijo ? p.getIdReservacion() : soloDigitosFolio(p.getIdReservacion());
            if (mostrarPrefijo) {
                System.out.printf("%-10s | %-12s | $%-10.2f | %-11s | %-18s%n",
                        p.getId(), resMostrar, p.getMonto(), p.getFechaPago(), p.getMetodoPago());
            } else {
                System.out.printf("%-12s | $%-10.2f | %-11s | %-18s%n",
                        resMostrar, p.getMonto(), p.getFechaPago(), p.getMetodoPago());
            }
        }
    }

    public void mostrarNotificaciones(List<Notificacion> notificaciones, String titulo) {
        System.out.println("\n--- " + titulo + " ---");
        System.out.printf("%-14s | %-9s | %-22s | %-10s | %-10s | %s%n",
                "ID", "EDITORIAL", "TITULO", "FECHA", "ESTADO", "MENSAJE");
        System.out.println("---------------------------------------------------------------------------------------------------------");
        if (notificaciones.isEmpty()) {
            System.out.println("(Sin notificaciones)");
        }
        for (Notificacion n : notificaciones) {
            System.out.printf("%-14s | %-9s | %-22s | %-10s | %-10s | %s%n",
                    n.getId(),
                    n.getIdEditorial(),
                    n.getTitulo(),
                    n.getFecha(),
                    n.isLeida() ? "Leida" : "NO LEIDA",
                    n.getMensaje());
        }
    }
}

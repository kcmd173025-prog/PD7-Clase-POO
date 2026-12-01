import controlador.FeriaControlador;
import java.time.LocalDate;
import vista.VistaConsola;

public class Main {
    public static void main(String[] args) {
        FeriaControlador controlador = new FeriaControlador();

        if (controlador.iniciarBaseDeDatos()) {
            controlador.listarStands();
            controlador.listarEditoriales();
            controlador.listarReservaciones();
            controlador.listarTodosLosPagos();
            String mesActual = LocalDate.now().toString().substring(0, 7);
            controlador.listarPagosPorMes(mesActual);
        }

        VistaConsola vista = new VistaConsola(controlador);
        vista.iniciar();
    }
}

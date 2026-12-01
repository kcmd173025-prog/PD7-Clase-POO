package excepciones;

public class PagoExcedidoException extends OperacionDominioException {
    public PagoExcedidoException(String mensaje) {
        super(mensaje);
    }
}

package excepciones;

public class FechaLimiteExcedidaException extends OperacionDominioException {
    public FechaLimiteExcedidaException(String mensaje) {
        super(mensaje);
    }
}

package excepciones;

public class OperacionDominioException extends Exception {
    public OperacionDominioException(String mensaje) {
        super(mensaje);
    }

    public OperacionDominioException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

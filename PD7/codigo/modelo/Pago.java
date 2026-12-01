package modelo;

public class Pago {
    private String id;
    private String idReservacion;
    private double monto;
    private String fechaPago;
    private String metodoPago;

    public Pago(String id, String idReservacion, double monto, String fechaPago, String metodoPago) {
        this.id = id;
        this.idReservacion = idReservacion;
        this.monto = monto;
        this.fechaPago = fechaPago;
        this.metodoPago = metodoPago;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIdReservacion() { return idReservacion; }
    public void setIdReservacion(String idReservacion) { this.idReservacion = idReservacion; }

    public double getMonto() { return monto; }
    public void setMonto(double monto) { this.monto = monto; }

    public String getFechaPago() { return fechaPago; }
    public void setFechaPago(String fechaPago) { this.fechaPago = fechaPago; }

    public String getMetodoPago() { return metodoPago; }
    public void setMetodoPago(String metodoPago) { this.metodoPago = metodoPago; }
}

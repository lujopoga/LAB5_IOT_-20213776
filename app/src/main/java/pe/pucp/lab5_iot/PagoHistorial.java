package pe.pucp.lab5_iot;

public class PagoHistorial {
    private String nombreServicio;
    private double montoPagado;
    private int diasAnticipacion;
    private long fechaPago;

    public PagoHistorial(String nombreServicio, double montoPagado,
                         int diasAnticipacion, long fechaPago) {
        this.nombreServicio = nombreServicio;
        this.montoPagado = montoPagado;
        this.diasAnticipacion = diasAnticipacion;
        this.fechaPago = fechaPago;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public double getMontoPagado() {
        return montoPagado;
    }

    public int getDiasAnticipacion() {
        return diasAnticipacion;
    }

    public long getFechaPago() {
        return fechaPago;
    }
}
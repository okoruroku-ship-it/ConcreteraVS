package Modelos;

import java.sql.Timestamp;

public class Pago {
    private int id;
    private int notaVentaId;
    private double monto;
    private String metodoPago;
    private String referencia;
    private String notas;
    private Timestamp fechaRegistro;

    // Relación con NotaVenta
    private NotaVenta notaVenta;

    // Getters y Setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public int getNotaVentaId() {
        return notaVentaId;
    }
    public void setNotaVentaId(int notaVentaId) {
        this.notaVentaId = notaVentaId;
    }

    public double getMonto() {
        return monto;
    }
    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getMetodoPago() {
        return metodoPago;
    }
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getReferencia() {
        return referencia;
    }
    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getNotas() {
        return notas;
    }
    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Timestamp getFechaRegistro() {
        return fechaRegistro;
    }
    public void setFechaRegistro(Timestamp fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public NotaVenta getNotaVenta() {
        return notaVenta;
    }
    public void setNotaVenta(NotaVenta notaVenta) {
        this.notaVenta = notaVenta;
    }
}

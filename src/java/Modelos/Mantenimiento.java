package Modelos;

import java.util.Date;

public class Mantenimiento {

    private int id;
    private String folio; // Folio único de la solicitud
    private String tipoCamion;
    private String descripcionProblema;
    private String responsableGerente;
    private Date fechaSolicitud;
    private String estado; // PENDIENTE, APROBADO, RECHAZADO
    private String placa; // Placa del camión

    private double presupuesto; // Solo se llena si el contador aprueba

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFolio() {
        return folio;
    }

    public void setFolio(String folio) {
        this.folio = folio;
    }

    public String getTipoCamion() {
        return tipoCamion;
    }

    public void setTipoCamion(String tipoCamion) {
        this.tipoCamion = tipoCamion;
    }

    public String getDescripcionProblema() {
        return descripcionProblema;
    }

    public void setDescripcionProblema(String descripcionProblema) {
        this.descripcionProblema = descripcionProblema;
    }

    public String getResponsableGerente() {
        return responsableGerente;
    }

    public void setResponsableGerente(String responsableGerente) {
        this.responsableGerente = responsableGerente;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(double presupuesto) {
        this.presupuesto = presupuesto;
    }
}

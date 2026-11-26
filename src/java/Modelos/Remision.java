package Modelos;

import java.sql.Timestamp;

public class Remision {

    private double cantidad;  // DEBE SER double, NO int

    private int id;
    private String folio;
    private int notaVentaId;
    private int clienteId;
    private String transportista;
    private String frente;
    private String numContrato;
    private String destino;
    private String tipoContratacion;
    private String observaciones;
    private int usuarioRegistro;
    private Timestamp fechaEntrega;
    private String numeroRemision;
    private Timestamp fechaRemision;
    private Cliente cliente;        // Relación con el objeto Cliente
    private String conductor;       // Nombre del conductor
    private double total;           // Monto total de la remisión
// NUEVOS CAMPOS
    private String producto;
   
    // Getters y Setters/ NUEVOS GETTERS Y SETTERS
    public String getProducto() {
        return producto;
    }
    
    public void setProducto(String producto) {
        this.producto = producto;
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

    public int getNotaVentaId() {
        return notaVentaId;
    }

    public void setNotaVentaId(int notaVentaId) {
        this.notaVentaId = notaVentaId;
    }

    public int getClienteId() {
        return clienteId;
    }

    public void setClienteId(int clienteId) {
        this.clienteId = clienteId;
    }

    public String getTransportista() {
        return transportista;
    }

    public void setTransportista(String transportista) {
        this.transportista = transportista;
    }

    public String getFrente() {
        return frente;
    }

    public void setFrente(String frente) {
        this.frente = frente;
    }

    public String getNumContrato() {
        return numContrato;
    }

    public void setNumContrato(String numContrato) {
        this.numContrato = numContrato;
    }

    public String getDestino() {
        return destino;
    }

    public void setDestino(String destino) {
        this.destino = destino;
    }

    public String getTipoContratacion() {
        return tipoContratacion;
    }

    public void setTipoContratacion(String tipoContratacion) {
        this.tipoContratacion = tipoContratacion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public int getUsuarioRegistro() {
        return usuarioRegistro;
    }

    public void setUsuarioRegistro(int usuarioRegistro) {
        this.usuarioRegistro = usuarioRegistro;
    }

    public Timestamp getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(Timestamp fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getNumeroRemision() {
        return numeroRemision;
    }

    public void setNumeroRemision(String numeroRemision) {
        this.numeroRemision = numeroRemision;
    }

    public Timestamp getFechaRemision() {
        return fechaRemision;
    }

    public void setFechaRemision(Timestamp fechaRemision) {
        this.fechaRemision = fechaRemision;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public String getConductor() {
        return conductor;
    }

    public void setConductor(String conductor) {
        this.conductor = conductor;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getCantidad() {  // DEBE RETORNAR double
        return cantidad;
    }
    
    public void setCantidad(double cantidad) {  // DEBE RECIBIR double
        this.cantidad = cantidad;
    }
}

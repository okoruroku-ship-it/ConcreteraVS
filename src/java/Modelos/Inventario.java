package Modelos;

import java.sql.Timestamp;

public class Inventario {
    private int id;
    private String producto;
    private int cantidad;
    private double precio;
    private String descripcion; 
    private String ubicacion;   
    private Timestamp fechaActualizacion; 
    private int planta; // 🔥 NUEVO CAMPO para enlazar con usuarios.planta_id

    // Constructor vacío
    public Inventario() {}

    // Getters y setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getProducto() {
        return producto;
    }
    public void setProducto(String producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public double getPrecio() {
        return precio;
    }
    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getUbicacion() {
        return ubicacion;
    }
    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public Timestamp getFechaActualizacion() {
        return fechaActualizacion;
    }
    public void setFechaActualizacion(Timestamp fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public int getPlanta() {
        return planta;
    }
    public void setPlanta(int planta) {
        this.planta = planta;
    }
}
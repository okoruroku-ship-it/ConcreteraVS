package Modelos;

import java.util.Date;

public class Pedido {
    private int id;
    private String cliente;
    private String obra;
    private String producto;
    private double cantidad;  // cambiar a double para coincidir con getDouble()
    private Date fecha;
    private String estado;  // agregar campo estado
    private Integer plantaId;

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public String getObra() { return obra; }
    public void setObra(String obra) { this.obra = obra; }

    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }

    public double getCantidad() { return cantidad; }
    public void setCantidad(double cantidad) { this.cantidad = cantidad; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public Integer getPlantaId() { return plantaId; }
    public void setPlantaId(Integer plantaId) { this.plantaId = plantaId; }
}

package Modelos;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Agregado {

    private int id;
    private String materialTipo; // AGUA, ARENA, etc.
    private String nombreEspecifico;
    private BigDecimal cantidad;
    private String unidadMedida;
    private BigDecimal precioUnitario;
    private BigDecimal precioTotalStock;
    private Timestamp ultimaActualizacion;
    private int plantaId;

    public Agregado() {
    }

    // Getter
    public int getPlantaId() {
        return plantaId;
    }

// Setter
    public void setPlantaId(int plantaId) {
        this.plantaId = plantaId;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMaterialTipo() {
        return materialTipo;
    }

    public void setMaterialTipo(String materialTipo) {
        this.materialTipo = materialTipo;
    }

    public String getNombreEspecifico() {
        return nombreEspecifico;
    }

    public void setNombreEspecifico(String nombreEspecifico) {
        this.nombreEspecifico = nombreEspecifico;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getPrecioTotalStock() {
        return precioTotalStock;
    }

    public void setPrecioTotalStock(BigDecimal precioTotalStock) {
        this.precioTotalStock = precioTotalStock;
    }

    public Timestamp getUltimaActualizacion() {
        return ultimaActualizacion;
    }

    public void setUltimaActualizacion(Timestamp ultimaActualizacion) {
        this.ultimaActualizacion = ultimaActualizacion;
    }
}

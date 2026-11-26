package Modelos;

import java.io.Serializable;
import java.util.Date;

/**
 * Modelo para el control de calidad de concreto (Rupturas de cilindros)
 */
public class PruebaCalidad implements Serializable {
    
    private int id;
    private int notaVentaId;        // Vinculación con la Nota de Venta o Folio
    private Date fechaColado;       // Fecha en que se tomó la muestra
    private int resistenciaObjetivo;// f'c esperado (Ej: 250, 300 kg/cm²)
    private double revenimiento;    // Slump (cm)
    private double temperatura;     // Temperatura del concreto (°C)
    
    // Resultados de las rupturas en prensa hidráulica
    private double r7;              // Resistencia a los 7 días (kg/cm²)
    private double r14;             // Resistencia a los 14 días (kg/cm²)
    private double r28;             // Resistencia a los 28 días (kg/cm²)
    
    private int usuarioId;          // Laboratorista que registró la prueba

    // Constructor vacío
    public PruebaCalidad() {
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getNotaVentaId() { return notaVentaId; }
    public void setNotaVentaId(int notaVentaId) { this.notaVentaId = notaVentaId; }

    public Date getFechaColado() { return fechaColado; }
    public void setFechaColado(Date fechaColado) { this.fechaColado = fechaColado; }

    public int getResistenciaObjetivo() { return resistenciaObjetivo; }
    public void setResistenciaObjetivo(int resistenciaObjetivo) { this.resistenciaObjetivo = resistenciaObjetivo; }

    public double getRevenimiento() { return revenimiento; }
    public void setRevenimiento(double revenimiento) { this.revenimiento = revenimiento; }

    public double getTemperatura() { return temperatura; }
    public void setTemperatura(double temperatura) { this.temperatura = temperatura; }

    public double getR7() { return r7; }
    public void setR7(double r7) { this.r7 = r7; }

    public double getR14() { return r14; }
    public void setR14(double r14) { this.r14 = r14; }

    public double getR28() { return r28; }
    public void setR28(double r28) { this.r28 = r28; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
}
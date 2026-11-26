package Modelos;

import java.util.Date;

public class Reporte {
    private int id;
    private String tipo;
    private String nombre;
    private Date fechaGeneracion;
    private String parametros;
    private int idUsuario;
    
    // Constructores
    public Reporte() {}
    
    public Reporte(int id, String tipo, String nombre, Date fechaGeneracion, String parametros, int idUsuario) {
        this.id = id;
        this.tipo = tipo;
        this.nombre = nombre;
        this.fechaGeneracion = fechaGeneracion;
        this.parametros = parametros;
        this.idUsuario = idUsuario;
    }
    
    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFechaGeneracion() {
        return fechaGeneracion;
    }

    public void setFechaGeneracion(Date fechaGeneracion) {
        this.fechaGeneracion = fechaGeneracion;
    }

    public String getParametros() {
        return parametros;
    }

    public void setParametros(String parametros) {
        this.parametros = parametros;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }
    
    @Override
    public String toString() {
        return "Reporte{" + "id=" + id + ", tipo=" + tipo + ", nombre=" + nombre + 
               ", fechaGeneracion=" + fechaGeneracion + ", parametros=" + parametros + 
               ", idUsuario=" + idUsuario + '}';
    }
}
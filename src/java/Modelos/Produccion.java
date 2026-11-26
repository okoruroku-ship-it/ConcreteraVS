package Modelos;

public class Produccion {
    private int id;
    private String concretera;
    private int cantidadProducida;
    private String fecha;

    // Constructor vacío
    public Produccion() {}

    // Getters y Setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public String getConcretera() {
        return concretera;
    }
    public void setConcretera(String concretera) {
        this.concretera = concretera;
    }

    public int getCantidadProducida() {
        return cantidadProducida;
    }
    public void setCantidadProducida(int cantidadProducida) {
        this.cantidadProducida = cantidadProducida;
    }

    public String getFecha() {
        return fecha;
    }
    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}

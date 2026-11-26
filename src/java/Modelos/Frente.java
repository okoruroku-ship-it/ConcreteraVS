package Modelos;

public class Frente {
    private int id;
    private String nombre;
    private Integer plantaId;

    public Frente() {}

    public Frente(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() { return id; }

    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getPlantaId() { return plantaId; }

    public void setPlantaId(Integer plantaId) { this.plantaId = plantaId; }
}

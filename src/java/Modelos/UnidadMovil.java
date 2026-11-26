package Modelos;

import java.sql.Timestamp;

public class UnidadMovil {
    private int id;
    private String tipo;             // "Coche", "Camión", "Mezcladora", etc.
    private String marca;
    private String modelo;
    private String placas;
    private String motor;            // Información del motor
    private double kilometraje;      // Kilómetros recorridos
    private double consumoDiesel;    // Lts consumidos
    private double consumoGasolina;  // Lts consumidos
    private int planta;              // Planta donde pertenece (filtrado)
    private Timestamp fechaRegistro;
    private Timestamp fechaActualizacion;

    // Constructor vacío
    public UnidadMovil() {}

    // Getters y setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public String getPlacas() { return placas; }
    public void setPlacas(String placas) { this.placas = placas; }

    public String getMotor() { return motor; }
    public void setMotor(String motor) { this.motor = motor; }

    public double getKilometraje() { return kilometraje; }
    public void setKilometraje(double kilometraje) { this.kilometraje = kilometraje; }

    public double getConsumoDiesel() { return consumoDiesel; }
    public void setConsumoDiesel(double consumoDiesel) { this.consumoDiesel = consumoDiesel; }

    public double getConsumoGasolina() { return consumoGasolina; }
    public void setConsumoGasolina(double consumoGasolina) { this.consumoGasolina = consumoGasolina; }

    public int getPlanta() { return planta; }
    public void setPlanta(int planta) { this.planta = planta; }

    public Timestamp getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Timestamp fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public Timestamp getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(Timestamp fechaActualizacion) { this.fechaActualizacion = fechaActualizacion; }
}

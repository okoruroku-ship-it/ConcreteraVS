package Modelos;

public class Concreteras {
    private int id;
    private String nombre;
    private String rfc;
    private String direccion;
    private String telefono;           // nuevo campo
    private String correo;             // nuevo campo
    private double produccionDiaria;
    private int numTrabajadores;
    private int numCamiones;
    private String horaApertura;
    private String horaCierre;
    private String responsable;
    private String telefonoResponsable;

    // Getters y Setters
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getRfc() {
        return rfc;
    }
    public void setRfc(String rfc) {
        this.rfc = rfc;
    }
    public String getDireccion() {
        return direccion;
    }
    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
    
    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }
    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public double getProduccionDiaria() {
        return produccionDiaria;
    }
    public void setProduccionDiaria(double produccionDiaria) {
        this.produccionDiaria = produccionDiaria;
    }
    public int getNumTrabajadores() {
        return numTrabajadores;
    }
    public void setNumTrabajadores(int numTrabajadores) {
        this.numTrabajadores = numTrabajadores;
    }
    public int getNumCamiones() {
        return numCamiones;
    }
    public void setNumCamiones(int numCamiones) {
        this.numCamiones = numCamiones;
    }
    public String getHoraApertura() {
        return horaApertura;
    }
    public void setHoraApertura(String horaApertura) {
        this.horaApertura = horaApertura;
    }
    public String getHoraCierre() {
        return horaCierre;
    }
    public void setHoraCierre(String horaCierre) {
        this.horaCierre = horaCierre;
    }
    public String getResponsable() {
        return responsable;
    }
    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }
    public String getTelefonoResponsable() {
        return telefonoResponsable;
    }
    public void setTelefonoResponsable(String telefonoResponsable) {
        this.telefonoResponsable = telefonoResponsable;
    }
}

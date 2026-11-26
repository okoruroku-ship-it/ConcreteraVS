package Modelos;

import java.util.Date;

public class Users {
    private int id;
    private String username;
    private String nombreCompleto;  // cambiado de nombre a nombreCompleto
    private String password;
    private String correo;
    private String rol;
    private Integer plantaId;
    private Date ultimoLogin;
    private boolean activo;

    public Users() {}

    public Users(int id, String username, String nombreCompleto, String password, String correo, String rol, Date ultimoLogin, boolean activo) {
        this.id = id;
        this.username = username;
        this.nombreCompleto = nombreCompleto;
        this.password = password;
        this.correo = correo;
        this.rol = rol;
        this.ultimoLogin = ultimoLogin;
        this.activo = activo;
    }

    // Getters y Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    // Métodos de compatibilidad para "nombre"
    public String getNombre() {
        return this.nombreCompleto;
    }
    public void setNombre(String nombre) {
        this.nombreCompleto = nombre;
    }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Integer getPlantaId() { return plantaId; }
    public void setPlantaId(Integer plantaId) { this.plantaId = plantaId; }

    public Date getUltimoLogin() { return ultimoLogin; }
    public void setUltimoLogin(Date ultimoLogin) { this.ultimoLogin = ultimoLogin; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}

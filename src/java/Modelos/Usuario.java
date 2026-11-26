package Modelos;

import java.sql.Timestamp;

public class Usuario {
    private int id;
    private String username;
    private String password;
    private String rol;
    private String nombreCompleto;
    private boolean activo;          // nuevo campo
    private Timestamp lastLogin;    // nuevo campo
    private int plantaId;           // nuevo campo para la planta asignada
    
    // Constructor, getters y setters
    public Usuario() {}

    public Usuario(String username, String password, String rol, String nombreCompleto) {
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.nombreCompleto = nombreCompleto;
    }
    
    // Getters y Setters para todos los campos
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    
    public boolean isActivo() { return activo; }           // getter para activo
    public void setActivo(boolean activo) { this.activo = activo; }  // setter para activo
    
    public Timestamp getLastLogin() { return lastLogin; }   // getter para lastLogin
    public void setLastLogin(Timestamp lastLogin) { this.lastLogin = lastLogin; }  // setter para lastLogin
    
    // Getter y Setter para plantaId
    public int getPlantaId() { return plantaId; }
    public void setPlantaId(int plantaId) { this.plantaId = plantaId; }
}
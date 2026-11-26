package Modelos;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Formula {
    private Integer id;  // antes int
    private String nombreFormula;
    private BigDecimal arena;
    private BigDecimal grava;
    private BigDecimal cemento;
    private BigDecimal agua;
    private BigDecimal aditivo1;
    private BigDecimal aditivo2;
    private BigDecimal aditivo3;
    private BigDecimal diesel;
    private BigDecimal d46;
    private BigDecimal b19;
    private BigDecimal grava34;
    private BigDecimal grava38;
    private BigDecimal precio;
    private Integer usuarioId;  // antes int
    private Integer plantaId;
    private Timestamp fechaCreacion;
    private Timestamp fechaActualizacion;

    // Constructor vacío
    public Formula() {}

    // Constructor completo
    public Formula(Integer id, String nombreFormula, BigDecimal arena, BigDecimal grava, BigDecimal cemento, BigDecimal agua,
                   BigDecimal aditivo1, BigDecimal aditivo2, BigDecimal aditivo3,
                   BigDecimal precio, Integer usuarioId, Timestamp fechaCreacion, Timestamp fechaActualizacion) {
        this.id = id;
        this.nombreFormula = nombreFormula;
        this.arena = arena;
        this.grava = grava;
        this.cemento = cemento;
        this.agua = agua;
        this.aditivo1 = aditivo1;
        this.aditivo2 = aditivo2;
        this.aditivo3 = aditivo3;
        this.diesel = BigDecimal.ZERO;
        this.d46 = BigDecimal.ZERO;
        this.b19 = BigDecimal.ZERO;
        this.grava34 = BigDecimal.ZERO;
        this.grava38 = BigDecimal.ZERO;
        this.precio = precio;
        this.usuarioId = usuarioId;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
    }

    // Getters y Setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombreFormula() {
        return nombreFormula;
    }

    public void setNombreFormula(String nombreFormula) {
        this.nombreFormula = nombreFormula;
    }

    public BigDecimal getArena() {
        return arena;
    }

    public void setArena(BigDecimal arena) {
        this.arena = arena;
    }

    public BigDecimal getGrava() {
        return grava;
    }

    public void setGrava(BigDecimal grava) {
        this.grava = grava;
    }

    public BigDecimal getCemento() {
        return cemento;
    }

    public void setCemento(BigDecimal cemento) {
        this.cemento = cemento;
    }

    public BigDecimal getAgua() {
        return agua;
    }

    public void setAgua(BigDecimal agua) {
        this.agua = agua;
    }

    public BigDecimal getAditivo1() {
        return aditivo1;
    }

    public void setAditivo1(BigDecimal aditivo1) {
        this.aditivo1 = aditivo1;
    }

    public BigDecimal getAditivo2() {
        return aditivo2;
    }

    public void setAditivo2(BigDecimal aditivo2) {
        this.aditivo2 = aditivo2;
    }

    public BigDecimal getAditivo3() {
        return aditivo3;
    }

    public void setAditivo3(BigDecimal aditivo3) {
        this.aditivo3 = aditivo3;
    }

    public BigDecimal getDiesel() {
        return diesel;
    }

    public void setDiesel(BigDecimal diesel) {
        this.diesel = diesel;
    }

    public BigDecimal getD46() {
        return d46;
    }

    public void setD46(BigDecimal d46) {
        this.d46 = d46;
    }

    public BigDecimal getB19() {
        return b19;
    }

    public void setB19(BigDecimal b19) {
        this.b19 = b19;
    }

    public BigDecimal getGrava34() {
        return grava34;
    }

    public void setGrava34(BigDecimal grava34) {
        this.grava34 = grava34;
    }

    public BigDecimal getGrava38() {
        return grava38;
    }

    public void setGrava38(BigDecimal grava38) {
        this.grava38 = grava38;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public Integer getPlantaId() {
        return plantaId;
    }

    public void setPlantaId(Integer plantaId) {
        this.plantaId = plantaId;
    }

    public Timestamp getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Timestamp getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Timestamp fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}

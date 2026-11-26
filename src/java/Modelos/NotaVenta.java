package Modelos;

import java.util.Date;
import java.sql.Timestamp;

public class NotaVenta {

    // Atributos base de la tabla notas_ventas
    private int id;
    private Integer idFor;           // mapea id_for (Integer para aceptar nulos)
    private int cliente;            // ID del cliente
    private Date fecha;             // mapea fecha (date)
    private String tipoPago;        // mapea tipo_pago
    private Integer diasCredito;    // mapea dias_credito (Integer para nulos)
    private double total;
    private String estatus;         // mapea estatus (Cotización, Autorizada, etc.)
    private String estadoVenta;     // mapea estado_venta (Pendiente, finalizada, etc.)
    private boolean autorizadaPorVendedor; // mapea autorizada_por_vendedor (tinyint)
    private boolean aceptadaPorGerente;   // mapea aceptada_por_gerente (tinyint)
    private double porcentajePagado;      // mapea porcentaje_pagado
    private Integer diasRestantes;        // mapea dias_restantes
    private Timestamp fechaRegistro;      // mapea fecha_registro
    private int plantaId;                 // mapea planta_id
    private Integer formulaId;            // formula seleccionada para produccion
    private String origenCotizacion;      // formula o producto
    private Double volumenM3;             // volumen vendido en m3
    private String ubicacionSuministro;   // direccion/ubicacion de entrega
    private Date fechaSuministro;         // fecha requerida de suministro
    private Timestamp fechaProgramadaSurtir; // fecha programada para cronograma
    private String clausulasPago;         // clausulas de pago / cuenta deposito
    private String clausulasSuministro;   // clausulas generales de suministro

    // Atributos auxiliares para visualización (Joins)
    private String nombreCliente; 
    private double totalPagado;  

    // Constructor vacío
    public NotaVenta() {
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getIdFor() { return idFor; }
    public void setIdFor(Integer idFor) { this.idFor = idFor; }

    public int getCliente() { return cliente; }
    public void setCliente(int cliente) { this.cliente = cliente; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public String getTipoPago() { return tipoPago; }
    public void setTipoPago(String tipoPago) { this.tipoPago = tipoPago; }

    public Integer getDiasCredito() { return diasCredito; }
    public void setDiasCredito(Integer diasCredito) { this.diasCredito = diasCredito; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public String getEstatus() { return estatus; }
    public void setEstatus(String estatus) { this.estatus = estatus; }

    public String getEstadoVenta() { return estadoVenta; }
    public void setEstadoVenta(String estadoVenta) { this.estadoVenta = estadoVenta; }

    public boolean isAutorizadaPorVendedor() { return autorizadaPorVendedor; }
    public void setAutorizadaPorVendedor(boolean autorizadaPorVendedor) { this.autorizadaPorVendedor = autorizadaPorVendedor; }

    public boolean isAceptadaPorGerente() { return aceptadaPorGerente; }
    public void setAceptadaPorGerente(boolean aceptadaPorGerente) { this.aceptadaPorGerente = aceptadaPorGerente; }

    public double getPorcentajePagado() { return porcentajePagado; }
    public void setPorcentajePagado(double porcentajePagado) { this.porcentajePagado = porcentajePagado; }

    public Integer getDiasRestantes() { return diasRestantes; }
    public void setDiasRestantes(Integer diasRestantes) { this.diasRestantes = diasRestantes; }

    public Timestamp getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Timestamp fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    public int getPlantaId() { return plantaId; }
    public void setPlantaId(int plantaId) { this.plantaId = plantaId; }

    public Integer getFormulaId() { return formulaId; }
    public void setFormulaId(Integer formulaId) { this.formulaId = formulaId; }

    public String getOrigenCotizacion() { return origenCotizacion; }
    public void setOrigenCotizacion(String origenCotizacion) { this.origenCotizacion = origenCotizacion; }

    public Double getVolumenM3() { return volumenM3; }
    public void setVolumenM3(Double volumenM3) { this.volumenM3 = volumenM3; }

    public String getUbicacionSuministro() { return ubicacionSuministro; }
    public void setUbicacionSuministro(String ubicacionSuministro) { this.ubicacionSuministro = ubicacionSuministro; }

    public Date getFechaSuministro() { return fechaSuministro; }
    public void setFechaSuministro(Date fechaSuministro) { this.fechaSuministro = fechaSuministro; }

    public Timestamp getFechaProgramadaSurtir() { return fechaProgramadaSurtir; }
    public void setFechaProgramadaSurtir(Timestamp fechaProgramadaSurtir) { this.fechaProgramadaSurtir = fechaProgramadaSurtir; }

    public String getClausulasPago() { return clausulasPago; }
    public void setClausulasPago(String clausulasPago) { this.clausulasPago = clausulasPago; }

    public String getClausulasSuministro() { return clausulasSuministro; }
    public void setClausulasSuministro(String clausulasSuministro) { this.clausulasSuministro = clausulasSuministro; }

    public String getNombreCliente() { return nombreCliente; }
    public void setNombreCliente(String nombreCliente) { this.nombreCliente = nombreCliente; }

    public double getTotalPagado() { return totalPagado; }
    public void setTotalPagado(double totalPagado) { this.totalPagado = totalPagado; }
}

package Modelos;

public class SurtidoResultado {
    private boolean success;
    private String message;
    private Integer remisionId;
    private String folioRemision;
    private Double volumenProgramadoM3;
    private Double volumenSurtidoM3;
    private Double volumenFaltanteM3;
    private String estadoAgenda;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getRemisionId() {
        return remisionId;
    }

    public void setRemisionId(Integer remisionId) {
        this.remisionId = remisionId;
    }

    public String getFolioRemision() {
        return folioRemision;
    }

    public void setFolioRemision(String folioRemision) {
        this.folioRemision = folioRemision;
    }

    public Double getVolumenProgramadoM3() {
        return volumenProgramadoM3;
    }

    public void setVolumenProgramadoM3(Double volumenProgramadoM3) {
        this.volumenProgramadoM3 = volumenProgramadoM3;
    }

    public Double getVolumenSurtidoM3() {
        return volumenSurtidoM3;
    }

    public void setVolumenSurtidoM3(Double volumenSurtidoM3) {
        this.volumenSurtidoM3 = volumenSurtidoM3;
    }

    public Double getVolumenFaltanteM3() {
        return volumenFaltanteM3;
    }

    public void setVolumenFaltanteM3(Double volumenFaltanteM3) {
        this.volumenFaltanteM3 = volumenFaltanteM3;
    }

    public String getEstadoAgenda() {
        return estadoAgenda;
    }

    public void setEstadoAgenda(String estadoAgenda) {
        this.estadoAgenda = estadoAgenda;
    }
}

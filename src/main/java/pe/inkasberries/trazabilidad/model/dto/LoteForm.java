package pe.inkasberries.trazabilidad.model.dto;

/**
 * Datos capturados en el formulario de lote (crear / editar).
 * Los valores llegan ya convertidos; la validación de negocio la hace el servicio.
 */
public class LoteForm {

    private Integer idCampo;
    private Integer idVariedad;
    private Integer idCampana;
    private String observaciones;

    public LoteForm() {
    }

    public LoteForm(Integer idCampo, Integer idVariedad, Integer idCampana, String observaciones) {
        this.idCampo = idCampo;
        this.idVariedad = idVariedad;
        this.idCampana = idCampana;
        this.observaciones = observaciones;
    }

    public Integer getIdCampo() { return idCampo; }
    public void setIdCampo(Integer idCampo) { this.idCampo = idCampo; }

    public Integer getIdVariedad() { return idVariedad; }
    public void setIdVariedad(Integer idVariedad) { this.idVariedad = idVariedad; }

    public Integer getIdCampana() { return idCampana; }
    public void setIdCampana(Integer idCampana) { this.idCampana = idCampana; }

    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}

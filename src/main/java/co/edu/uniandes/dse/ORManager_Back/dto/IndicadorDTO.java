package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class IndicadorDTO {
    
    private String nombre;
    private String descripcion;
    private Float valor;
    private String periodo;
    private ReporteUtilizacionDTO reporte;
}

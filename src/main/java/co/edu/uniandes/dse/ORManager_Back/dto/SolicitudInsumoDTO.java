package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.Date;

import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity.ESTADOSOLICITUD;
import lombok.Data;

@Data
public class SolicitudInsumoDTO {
    
    private Long id;
    private Integer cantidad;
    private ESTADOSOLICITUD estado;
    private Date fecha;
    private String tipoInsumo;
}

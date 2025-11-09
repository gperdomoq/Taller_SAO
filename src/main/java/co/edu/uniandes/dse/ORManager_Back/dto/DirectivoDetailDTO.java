package co.edu.uniandes.dse.ORManager_Back.dto;
import java.util.List;

import lombok.Data;

@Data
public class DirectivoDetailDTO extends DirectivoDTO{
    
    private List<ReporteUtilizacionDTO> reportesUtilizacion;
}

package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReporteUtilizacionDTO {
    private Long id;
    private LocalDateTime fechaGeneracion;
    private String rango;
    private DirectivoDTO directivo;
    
}

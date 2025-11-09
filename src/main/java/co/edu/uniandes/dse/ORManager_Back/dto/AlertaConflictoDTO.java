package co.edu.uniandes.dse.ORManager_Back.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AlertaConflictoDTO {
    
    private Long id;
    private String tipo;
    private String mensaje;
    private LocalDateTime fecha;
    private boolean resuelto;
    private AsignacionEquipoDTO asignacionEquipo;

}

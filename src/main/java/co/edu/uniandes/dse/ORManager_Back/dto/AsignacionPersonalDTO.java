package co.edu.uniandes.dse.ORManager_Back.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AsignacionPersonalDTO {
    
    enum RolSistema 
    {
    ADMINISTRADOR, PERSONAL_APOYO, CIRUJANO, ANESTESIOLOGO, ENFERMERA, DIRECTIVO
    }
    private Long id;
    public RolSistema rol;
    private LocalDateTime fechaAsignacion;
}

package co.edu.uniandes.dse.ORManager_Back.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AsignacionEquipoDTO {

    private Long id;
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private EquipoDTO equipo;
    private CirugiaDTO cirugia;
    
}

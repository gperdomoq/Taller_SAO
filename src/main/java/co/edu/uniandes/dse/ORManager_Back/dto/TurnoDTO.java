package co.edu.uniandes.dse.ORManager_Back.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class TurnoDTO {

    private Long id;

    enum TipoTurno {
        CIRUGIA, DESCANSO, ACTIVO
    }

    enum EstadoTurno {
        PENDIENTE, CONFIRMADO, CANCELADO
    }

    private LocalDateTime inicioTurno;
    private LocalDateTime finTurno;
    private EstadoTurno estado;
    private TipoTurno tipoTurno;

    
    private PersonalMedicoDTO personalMedico;
    
}

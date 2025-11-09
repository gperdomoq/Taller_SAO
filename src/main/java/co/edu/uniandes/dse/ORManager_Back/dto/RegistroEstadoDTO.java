package co.edu.uniandes.dse.ORManager_Back.dto;

import java.time.LocalDate;

import co.edu.uniandes.dse.ORManager_Back.entities.EstadoCirugiaEntity;
import lombok.Data;

/** DTO base (sin colecciones) */
@Data
public class RegistroEstadoDTO {
    private Long id;
    private LocalDate fecha;
    private EstadoCirugiaEntity nuevoEstado;
    private String observaciones;

    // Referencias simples
    private Long enfermeraId; // actualizadaPor
    private Long cirugiaId;   // cirugia
}

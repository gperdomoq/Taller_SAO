package co.edu.uniandes.dse.ORManager_Back.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class AlertaConflictoEntity extends BaseEntity {
    
    private String tipo;

    private String mensaje;

    private LocalDateTime fecha;

    private boolean resuelto;

    @PodamExclude
    @ManyToOne
    @JoinColumn(name = "asignacion_equipo_id", nullable = false)
    private AsignacionEquipoEntity asignacionEquipo; 


}

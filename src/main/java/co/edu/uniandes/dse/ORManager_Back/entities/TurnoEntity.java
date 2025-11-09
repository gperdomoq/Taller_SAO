package co.edu.uniandes.dse.ORManager_Back.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity

public class TurnoEntity extends BaseEntity {

    public enum TipoTurno {
        CIRUGIA, DESCANSO, ACTIVO
    }

    public enum EstadoTurno {
        PENDIENTE, CONFIRMADO, CANCELADO, EN_CURSO, COMPLETADO
    }

    private LocalDateTime inicioTurno;
    private LocalDateTime finTurno;

    @Enumerated(EnumType.STRING)
    private EstadoTurno estado;

    @Enumerated(EnumType.STRING)
    private TipoTurno tipoTurno;

    @PodamExclude
    @ManyToOne
    private PersonalMedicoEntity personalMedico;

    @PodamExclude
    @ManyToMany
    @JoinTable(name = "turno_cirugia",joinColumns = @JoinColumn(name = "turno_id"),
        inverseJoinColumns = @JoinColumn(name = "cirugia_id"))
    private List<CirugiaEntity> cirugias = new ArrayList<>();

}

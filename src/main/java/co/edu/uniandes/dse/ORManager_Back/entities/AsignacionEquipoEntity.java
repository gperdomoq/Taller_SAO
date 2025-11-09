package co.edu.uniandes.dse.ORManager_Back.entities;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class AsignacionEquipoEntity extends BaseEntity {
    
    private LocalDateTime fechaInicio;

    private LocalDateTime fechaFin;

    @PodamExclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private EquipoEntity equipo;

    @PodamExclude
    @OneToMany(mappedBy = "asignacionEquipo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AlertaConflictoEntity> alertas = new ArrayList<>();

    @PodamExclude
    @ManyToOne
    @JoinColumn(name = "cirugia_id")
    private CirugiaEntity cirugia;
}

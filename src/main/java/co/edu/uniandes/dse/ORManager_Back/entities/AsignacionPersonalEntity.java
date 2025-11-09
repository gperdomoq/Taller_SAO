package co.edu.uniandes.dse.ORManager_Back.entities;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class AsignacionPersonalEntity extends BaseEntity {

    enum RolSistema 
    {
    ADMINISTRADOR, PERSONAL_APOYO, CIRUJANO, ANESTESIOLOGO, ENFERMERA, DIRECTIVO
    }

    public RolSistema rol;
    private LocalDateTime fechaAsignacion;

    @PodamExclude
    @ManyToOne
    private CirugiaEntity cirugia;

    @PodamExclude
    @OneToOne
    private PersonalMedicoEntity personalMedico;
}

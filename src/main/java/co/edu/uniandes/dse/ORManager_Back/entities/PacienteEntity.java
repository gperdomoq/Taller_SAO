package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.List;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;
import jakarta.persistence.*;

@Data
@Entity
public class PacienteEntity extends PersonaEntity {

    private String noHistoria;

    @PodamExclude
    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DocumentoMedicoEntity> documentos;

    @PodamExclude
    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExamenEntity> examenes;

    @PodamExclude
    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CirugiaEntity> cirugias;

    @PodamExclude
    @OneToOne(mappedBy = "paciente", cascade = CascadeType.ALL, orphanRemoval = true)
    private HistoriaClinicaEntity historial;

}

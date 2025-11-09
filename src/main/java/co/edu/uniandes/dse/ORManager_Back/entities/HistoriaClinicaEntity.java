package co.edu.uniandes.dse.ORManager_Back.entities;

import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;


@Data
@Entity
public class HistoriaClinicaEntity extends BaseEntity{

    private Date cambioFecha;
    private String estado;
    private String nota;

    @PodamExclude
    @OneToOne
    //@JoinColumn(name = "paciente_id", nullable = false, uique = true)
    private PacienteEntity paciente;

    @PodamExclude
    @OneToMany(mappedBy = "historiaClinica", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExamenEntity> examenes = new ArrayList<>();

    @PodamExclude
    @ManyToOne
    private CirugiaEntity cirugia;
}

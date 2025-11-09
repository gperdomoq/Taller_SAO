package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.Date;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class ExamenEntity extends BaseEntity {

    private String tipo;
    private Date fecha;
    private String resultadoResumen;
    private String uriArchivo;

    @PodamExclude
    @ManyToOne
    private HistoriaClinicaEntity historiaClinica;

    @PodamExclude
    @ManyToOne
    private CirugiaEntity cirugia;

    @PodamExclude
    @ManyToOne
    private PacienteEntity paciente;

}

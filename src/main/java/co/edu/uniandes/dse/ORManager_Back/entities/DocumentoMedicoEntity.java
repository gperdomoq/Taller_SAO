package co.edu.uniandes.dse.ORManager_Back.entities;

import java.time.LocalDateTime;
import jakarta.persistence.*;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class DocumentoMedicoEntity extends BaseEntity{

    @Enumerated(EnumType.STRING)
    private TipoDocumentoEntity tipo;       // enum: RADIOGRAFIA, ECOGRAFIA, etc.

    private String uriArchivo;        // ruta/URL del archivo
    private LocalDateTime fecha;      // datetime

    @Column(length = 1000)
    private String descripcion;

    /** N..1 con Paciente  */
    @PodamExclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "paciente_id", nullable = false)
    private PacienteEntity paciente;

    @PodamExclude
    @ManyToOne
    private CirugiaEntity cirugia;
}
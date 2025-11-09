package co.edu.uniandes.dse.ORManager_Back.entities;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import co.edu.uniandes.dse.ORManager_Back.podam.RangoHoraFinStrategy;
import co.edu.uniandes.dse.ORManager_Back.podam.RangoHoraInicioStrategy;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;



import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;
import uk.co.jemos.podam.common.PodamStrategyValue;


@Data
@Entity
public class CirugiaEntity extends BaseEntity{
    private String procedimiento;
    private boolean urgente;
    private LocalDate fecha;

    @PodamStrategyValue(RangoHoraInicioStrategy.class)
    private LocalTime horaInicio;

    @PodamStrategyValue(RangoHoraFinStrategy.class)
    private LocalTime horaFin;

    @PodamStrategyValue(RangoHoraInicioStrategy.class)
    private LocalTime horaInicioReal;

    @PodamStrategyValue(RangoHoraFinStrategy.class)
    private LocalTime horaFinReal;

    private int duracionEstimadaMin;
    private int duracionRealMin;

        @Enumerated(EnumType.STRING)
        private EstadoCirugiaEntity estado;

    @PodamExclude
    @OneToMany(mappedBy = "cirugia", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<ExamenEntity> examenes = new ArrayList<>();
    //Revisar ya que no se conecta directamente con Examen si no con HistoriaClinica

    @PodamExclude
    @OneToMany(mappedBy = "cirugia", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<RegistroEstadoEntity> registros = new ArrayList<>();

    @PodamExclude
    @OneToMany(mappedBy = "cirugia", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<DocumentoMedicoEntity> documentosmedicos = new ArrayList<>();

    @PodamExclude
    @OneToMany(mappedBy = "cirugia", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<AsignacionEquipoEntity> asignacionesequipos = new ArrayList<>();

    @PodamExclude
    @OneToMany(mappedBy = "cirugia", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<SolicitudInsumoEntity> solicitudesinsumos = new ArrayList<>();

    @PodamExclude
    @ManyToOne
    @JoinColumn(name = "quirofano")
    private QuirofanoEntity quirofano;

    @PodamExclude
    @ManyToMany(mappedBy = "cirugias")
    private List<TurnoEntity> turnos = new ArrayList<>();
   
    @PodamExclude
    @OneToMany(mappedBy = "cirugia", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<AsignacionPersonalEntity> asignacionespersonales = new ArrayList<>();

    @PodamExclude
    @ManyToOne
    private PacienteEntity paciente;

    @PodamExclude
    @ManyToOne
    private AgendaCirugiaEntity agenda;

    @PodamExclude
    @OneToMany(mappedBy = "cirugia", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<HistoriaClinicaEntity> historiasclinicas = new ArrayList<>();
}

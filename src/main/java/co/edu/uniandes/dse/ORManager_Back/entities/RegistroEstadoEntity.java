package co.edu.uniandes.dse.ORManager_Back.entities;
import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

/**
 * Registro de cambio de estado de una cirugía, creado por una enfermera.
 */
@Data
@Entity
public class RegistroEstadoEntity extends BaseEntity {

    private LocalDate fecha;          // fecha del cambio

    @Enumerated(EnumType.STRING)
    private EstadoCirugiaEntity nuevoEstado; // nuevo estado de la cirugía

    @Column(length = 1000)
    private String observaciones;     // notas adicionales

    /** Relación con Enfermera (N:1 pero aquí es 1:1 por requerimiento) */
    @PodamExclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enfermera_id", nullable = false)
    private EnfermeraEntity actualizadaPor;

    /** Relación con Cirugia (N:1) */
    @PodamExclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cirugia_id", nullable = false)
    private CirugiaEntity cirugia;
}
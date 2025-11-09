package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.Date;



import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;


import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;


@Data
@Entity

public class SolicitudInsumoEntity extends BaseEntity{

    public enum ESTADOSOLICITUD {
        PENDIENTE, APROBADA, RECHAZADA
    }
    
    private Integer cantidad;
    @Enumerated(EnumType.STRING)
    private ESTADOSOLICITUD estado;
    private Date fecha;
    private String tipoInsumo; 

    
    @PodamExclude
    @ManyToOne
    private InventarioEntity inventario;

    @PodamExclude
    @OneToOne
    @JoinColumn(name = "enfermera_id")
    private EnfermeraEntity enfermera;

    @PodamExclude
    @ManyToOne
    private CirugiaEntity cirugia;
    
}

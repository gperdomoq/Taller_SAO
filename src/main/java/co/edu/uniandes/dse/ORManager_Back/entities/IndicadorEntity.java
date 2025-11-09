package co.edu.uniandes.dse.ORManager_Back.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;



@Data
@Entity
public class IndicadorEntity extends BaseEntity{
    
    private String nombre;
    private String descripcion;
    private Float valor;
    private String periodo;
    
    @PodamExclude
    @ManyToOne
    private ReporteUtilizacionEntity reporte;
}

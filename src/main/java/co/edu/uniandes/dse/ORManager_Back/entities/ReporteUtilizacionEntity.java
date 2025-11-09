package co.edu.uniandes.dse.ORManager_Back.entities;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;


import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;


@Data
@Entity
public class ReporteUtilizacionEntity extends BaseEntity{
    
    private Date fechaGeneracion;
    private String rango;

    @PodamExclude
    @OneToMany(mappedBy = "reporte", cascade = CascadeType.PERSIST, orphanRemoval = true)
    private List<IndicadorEntity> indicadores = new ArrayList<>();
    
    @PodamExclude
    @ManyToOne
    private DirectivoEntity consultadoPor;
}

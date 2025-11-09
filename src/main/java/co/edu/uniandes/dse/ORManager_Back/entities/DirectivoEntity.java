package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

/** Directivo: subclase de Persona que consulta múltiples reportes de utilización. */
@Data
@Entity
public class DirectivoEntity extends PersonaEntity {

    @PodamExclude
    @OneToMany(mappedBy = "consultadoPor", fetch = FetchType.LAZY)
    private List<ReporteUtilizacionEntity> reportesUtilizacion = new ArrayList<>();
}
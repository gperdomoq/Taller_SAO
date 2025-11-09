package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class EnfermeraEntity extends PersonalMedicoEntity 
{
    @PodamExclude
    @OneToMany(mappedBy = "actualizadaPor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RegistroEstadoEntity> registros = new ArrayList<>();

    @PodamExclude
    @OneToOne(mappedBy = "enfermera")
    private SolicitudInsumoEntity solicitudInsumo;
}

package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class PersonalMedicoEntity extends PersonaEntity 
{

    private String especialidad;
    private boolean disponible;
    
    @PodamExclude
    @OneToMany(mappedBy = "personalMedico", fetch = FetchType.LAZY)
    private List<TurnoEntity> turnos = new ArrayList<>(); 
    

    @PodamExclude
    @OneToOne
    private AsignacionPersonalEntity asignacionPersonal;



}

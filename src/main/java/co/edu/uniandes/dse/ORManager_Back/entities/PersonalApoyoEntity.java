package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class PersonalApoyoEntity extends PersonaEntity{

    @PodamExclude
    @ManyToMany
    @JoinTable(name = "personal_quirofano",
        joinColumns = @JoinColumn(name = "personal_id"),
        inverseJoinColumns = @JoinColumn(name = "quirofano_id"))
    private List<QuirofanoEntity> quirofanos = new ArrayList<>();

    @PodamExclude
    @ManyToMany
    @JoinTable(name = "personal_equipo",
        joinColumns = @JoinColumn(name = "personal_id"),
        inverseJoinColumns = @JoinColumn(name = "equipo_id"))
    private List<EquipoEntity> equipos = new ArrayList<>();
}

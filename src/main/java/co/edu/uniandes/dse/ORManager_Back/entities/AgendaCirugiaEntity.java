package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

/** Agenda de un Administrador (1:1). */
@Data
@Entity
public class AgendaCirugiaEntity extends BaseEntity{

    private String nombre;   // nombre:string

    @PodamExclude
    @OneToOne(mappedBy = "agenda")
    //@JoinColumn(name = "administrador_id", nullable = false, unique = true)
    private AdministradorEntity administrador;

    @PodamExclude
    @OneToMany(mappedBy = "agenda")
    private List<CirugiaEntity> cirugias;
}
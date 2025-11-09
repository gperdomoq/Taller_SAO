package co.edu.uniandes.dse.ORManager_Back.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.OneToMany;
import lombok.Data;
import java.util.List;

/** Superclase para usuarios/personas del sistema. */
@Data
@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class PersonaEntity extends BaseEntity {

    private String nombre;       // nombre:string
    private String contacto;     // contacto:string

    @OneToMany(mappedBy = "persona")
    private List<UsuarioSistemaEntity> usuariosSistema; 
}
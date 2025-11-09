package co.edu.uniandes.dse.ORManager_Back.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class UsuarioSistemaEntity extends BaseEntity {

    public enum RolSistema 
    {
    ADMINISTRADOR, PERSONAL_APOYO, CIRUJANO, ANESTESIOLOGO, ENFERMERA, DIRECTIVO
    }

    private String username;
    private String hashPassword;
    private RolSistema rol;
    private boolean activo;

    @PodamExclude
    @ManyToOne //(optional = true)
    private PersonaEntity persona;
}
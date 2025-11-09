package co.edu.uniandes.dse.ORManager_Back.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

/**
 * Administrador: hereda de Persona.
 * No añade atributos. Tiene una Agenda de Cirugías (1:1).
 */
@Data
@Entity
public class AdministradorEntity extends PersonaEntity {

    @PodamExclude
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, optional = true)
    private AgendaCirugiaEntity agenda;
}
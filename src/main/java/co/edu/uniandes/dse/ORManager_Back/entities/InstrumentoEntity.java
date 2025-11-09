package co.edu.uniandes.dse.ORManager_Back.entities;

import jakarta.persistence.Entity;
import lombok.Data;

@Data
@Entity
public class InstrumentoEntity extends InsumoEntity{

    private Boolean esterilizado;
    private Boolean reutilizable;
    
}

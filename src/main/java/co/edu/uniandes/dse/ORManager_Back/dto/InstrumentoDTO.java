package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class InstrumentoDTO extends InsumoDTO {

    private Boolean esterilizado;
    private Boolean reutilizable;

}

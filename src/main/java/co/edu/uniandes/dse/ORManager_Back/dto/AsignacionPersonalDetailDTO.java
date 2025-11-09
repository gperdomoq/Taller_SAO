package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class AsignacionPersonalDetailDTO extends AsignacionPersonalDTO {

    private CirugiaDTO cirugia;
    private PersonalMedicoDTO personalMedico;
    
}

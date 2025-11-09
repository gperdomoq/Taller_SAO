package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class PersonalMedicoDetailDTO extends PersonalMedicoDTO {

    private List<TurnoDTO> turnos = new ArrayList<>();

    private AsignacionPersonalDTO asignacionPersonal;
    
}

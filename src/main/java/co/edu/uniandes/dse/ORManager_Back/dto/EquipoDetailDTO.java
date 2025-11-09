package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class EquipoDetailDTO extends EquipoDTO {

    private List<AsignacionEquipoDTO> asignaciones = new ArrayList<>();
    private List<PersonalApoyoDTO> personalApoyo = new ArrayList<>();
    
}

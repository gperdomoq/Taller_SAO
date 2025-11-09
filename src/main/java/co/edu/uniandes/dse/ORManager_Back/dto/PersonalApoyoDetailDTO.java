package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class PersonalApoyoDetailDTO {

    private List<QuirofanoDTO> quirofanos = new ArrayList<>();
    private List<EquipoDTO> equipos = new ArrayList<>();
    
}

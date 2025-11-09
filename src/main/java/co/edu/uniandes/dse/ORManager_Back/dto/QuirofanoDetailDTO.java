package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class QuirofanoDetailDTO extends QuirofanoDTO {

    private List<CirugiaDTO> cirugias = new ArrayList<>();
    private List<PersonalApoyoDTO> personalApoyo = new ArrayList<>();
    
}

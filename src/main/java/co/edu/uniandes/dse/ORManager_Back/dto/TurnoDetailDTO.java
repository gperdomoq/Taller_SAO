package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;


@Data
public class TurnoDetailDTO extends TurnoDTO {

    private List<CirugiaDTO> cirugias = new ArrayList<>();

}

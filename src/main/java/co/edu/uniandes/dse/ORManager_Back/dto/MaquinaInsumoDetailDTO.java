package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class MaquinaInsumoDetailDTO extends MaquinaInsumoDTO {

    private List<InsumoDTO> insumos = new ArrayList<>();

}

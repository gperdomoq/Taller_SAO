package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class InstrumentoDetailDTO extends InstrumentoDTO {

    // Muchos a 1
    private List<InsumoDTO> insumos = new ArrayList<>();

}

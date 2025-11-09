package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class ProtesisDetailDTO extends ProtesisDTO {

    // Muchos a 1
    private InventarioDTO inventario;

}

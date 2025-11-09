package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class InsumoDetailDTO extends InsumoDTO {

    // Muchos a 1
    private InventarioDTO inventario;

    // Muchos a Muchos con SolicitudInsumo
    private List<SolicitudInsumoDTO> solicitudes = new ArrayList<>();

}

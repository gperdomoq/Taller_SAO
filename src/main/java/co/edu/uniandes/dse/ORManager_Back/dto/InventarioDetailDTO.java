package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class InventarioDetailDTO extends InventarioDTO {

    private List<InsumoDTO> insumos = new ArrayList<>();
    private List<SolicitudInsumoDTO> solicitudesInsumo = new ArrayList<>();

}
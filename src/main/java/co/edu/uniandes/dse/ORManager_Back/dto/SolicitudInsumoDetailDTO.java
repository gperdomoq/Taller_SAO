package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.List;

import co.edu.uniandes.dse.ORManager_Back.dto.RegistroEstadoDetailDTO.EnfermeraDTO;
import lombok.Data;

@Data
public class SolicitudInsumoDetailDTO extends SolicitudInsumoDTO {

    private List<InsumoDTO> insumos;     
    private EnfermeraDTO enfermera;      
    private CirugiaDTO cirugia;          
    private InventarioDTO inventario;    
    
}

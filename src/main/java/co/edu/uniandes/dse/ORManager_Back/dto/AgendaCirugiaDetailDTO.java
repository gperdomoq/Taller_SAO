package co.edu.uniandes.dse.ORManager_Back.dto;
import java.util.List;

import lombok.Data;

@Data
public class AgendaCirugiaDetailDTO extends AgendaCirugiaDTO{

    private AdministradorDTO administrador;
    private List<CirugiaDTO> cirugias;
    
}

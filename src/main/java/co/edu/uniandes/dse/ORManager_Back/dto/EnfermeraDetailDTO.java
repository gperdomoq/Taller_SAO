package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;
import lombok.Data;

@Data
public class EnfermeraDetailDTO extends EnfermeraDTO {
    
    private List<RegistroEstadoEntity> registros = new ArrayList<>();
    private SolicitudInsumoDTO solicitudInsumo;

}

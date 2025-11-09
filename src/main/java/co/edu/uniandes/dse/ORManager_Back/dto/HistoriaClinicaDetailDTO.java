package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import lombok.Data;

@Data
public class HistoriaClinicaDetailDTO {
    
    private List<ExamenEntity> examenes = new ArrayList<>();
    private CirugiaEntity cirugia;
}

package co.edu.uniandes.dse.ORManager_Back.dto;

import java.sql.Date;

import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import lombok.Data;

@Data
public class HistoriaClinicaDTO {
    
    private Date cambioFecha;
    private String estado;
    private String nota;
    
    private PacienteEntity paciente;
}

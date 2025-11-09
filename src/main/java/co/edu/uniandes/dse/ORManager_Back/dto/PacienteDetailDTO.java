package co.edu.uniandes.dse.ORManager_Back.dto;
import java.util.List;
import lombok.Data;

@Data
public class PacienteDetailDTO {

    private List<DocumentoMedicoDTO> documentos;
    private List<ExamenDTO> examenes;
    private List<CirugiaDTO> cirugias;
    private HistoriaClinicaDTO historial;

    
}

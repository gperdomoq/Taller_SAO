package co.edu.uniandes.dse.ORManager_Back.dto;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class CirugiaDetailDTO extends CirugiaDTO {
    
    private List<TurnoDTO> turnos = new ArrayList<>();
    private List<AsignacionEquipoDTO> asignacionesequipos = new ArrayList<>();
    private List<SolicitudInsumoDTO> solicitudesinsumos = new ArrayList<>();
    private List<HistoriaClinicaDTO> historiasclinicas = new ArrayList<>();
    private List<AsignacionPersonalDTO> asignacionespersonales = new ArrayList<>();
    private List<DocumentoMedicoDTO> documentosmedicos = new ArrayList<>();
    private List<RegistroEstadoDTO> registros = new ArrayList<>();
    
}

package co.edu.uniandes.dse.ORManager_Back.dto;

import java.time.LocalDateTime;

import co.edu.uniandes.dse.ORManager_Back.entities.TipoDocumentoEntity;
import lombok.Data;

/** DTO base para CRUD de DocumentoMedico */
@Data
public class DocumentoMedicoDTO {
    private Long id;
    private TipoDocumentoEntity tipo;
    private String uriArchivo;
    private LocalDateTime fecha;
    private String descripcion;

    // IDs directos para facilitar el front cuando solo necesites referencias
    private Long pacienteId;
    private Long cirugiaId;
}


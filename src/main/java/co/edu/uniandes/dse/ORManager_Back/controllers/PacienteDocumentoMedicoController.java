// PacienteDocumentoMedicoController.java
package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.DocumentoMedicoDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.DocumentoMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.PacienteDocumentoMedicoService;

@RestController
@RequestMapping("/pacientes/{pacienteId}/documentos-medicos")
public class PacienteDocumentoMedicoController {

    @Autowired private PacienteDocumentoMedicoService service;
    @Autowired private ModelMapper modelMapper;

    /** Asociar documento EXISTENTE a paciente */
    @PostMapping("/{documentoId}")
    @ResponseStatus(HttpStatus.OK)
    public DocumentoMedicoDetailDTO addDocumento(@PathVariable Long pacienteId, @PathVariable Long documentoId)
            throws EntityNotFoundException {
        DocumentoMedicoEntity e = service.addDocumentoToPaciente(pacienteId, documentoId);
        return modelMapper.map(e, DocumentoMedicoDetailDTO.class);
    }

    /** Obtener documentos del paciente */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DocumentoMedicoDetailDTO> getDocumentos(@PathVariable Long pacienteId)
            throws EntityNotFoundException {
        List<DocumentoMedicoEntity> list = service.getDocumentosByPaciente(pacienteId);
        return modelMapper.map(list, new TypeToken<List<DocumentoMedicoDetailDTO>>(){}.getType());
    }

    /** Reemplazar TODOS los documentos del paciente por una lista de IDs */
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DocumentoMedicoDetailDTO> replaceDocumentos(@PathVariable Long pacienteId,
                                                            @RequestBody List<Long> nuevosDocumentoIds)
            throws EntityNotFoundException {
        List<DocumentoMedicoEntity> list = service.replaceDocumentos(pacienteId, nuevosDocumentoIds);
        return modelMapper.map(list, new TypeToken<List<DocumentoMedicoDetailDTO>>(){}.getType());
    }

    /** Remover un documento del paciente */
    @DeleteMapping("/{documentoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeDocumento(@PathVariable Long pacienteId, @PathVariable Long documentoId)
            throws EntityNotFoundException {
        service.removeDocumentoFromPaciente(pacienteId, documentoId);
    }
}

// CirugiaDocumentoMedicoController.java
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
import co.edu.uniandes.dse.ORManager_Back.services.CirugiaDocumentoMedicoService;

@RestController
@RequestMapping("/cirugias/{cirugiaId}/documentos-medicos")
public class CirugiaDocumentoMedicoController {

    @Autowired private CirugiaDocumentoMedicoService service;
    @Autowired private ModelMapper modelMapper;

    /** Asociar documento EXISTENTE a la cirugía */
    @PostMapping("/{documentoId}")
    @ResponseStatus(HttpStatus.OK)
    public DocumentoMedicoDetailDTO addDocumento(@PathVariable Long cirugiaId, @PathVariable Long documentoId)
            throws EntityNotFoundException {
        DocumentoMedicoEntity e = service.addDocumentoToCirugia(cirugiaId, documentoId);
        return modelMapper.map(e, DocumentoMedicoDetailDTO.class);
    }

    /** Obtener documentos de la cirugía */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DocumentoMedicoDetailDTO> getDocumentos(@PathVariable Long cirugiaId)
            throws EntityNotFoundException {
        List<DocumentoMedicoEntity> list = service.getDocumentosByCirugia(cirugiaId);
        return modelMapper.map(list, new TypeToken<List<DocumentoMedicoDetailDTO>>(){}.getType());
    }

    /** Reemplazar TODOS los documentos asociados por una nueva lista de IDs */
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DocumentoMedicoDetailDTO> replaceDocumentos(@PathVariable Long cirugiaId,
                                                            @RequestBody List<Long> nuevosDocumentoIds)
            throws EntityNotFoundException {
        List<DocumentoMedicoEntity> list = service.replaceDocumentos(cirugiaId, nuevosDocumentoIds);
        return modelMapper.map(list, new TypeToken<List<DocumentoMedicoDetailDTO>>(){}.getType());
    }

    /** Remover un documento específico de la cirugía */
    @DeleteMapping("/{documentoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeDocumento(@PathVariable Long cirugiaId, @PathVariable Long documentoId)
            throws EntityNotFoundException {
        service.removeDocumentoFromCirugia(cirugiaId, documentoId);
    }
}

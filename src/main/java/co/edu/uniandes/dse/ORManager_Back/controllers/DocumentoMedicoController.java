package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.DocumentoMedicoDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.DocumentoMedicoDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.DocumentoMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PacienteRepository;
import co.edu.uniandes.dse.ORManager_Back.services.DocumentoMedicoService;

@RestController
@RequestMapping(value = "/documentos")
public class DocumentoMedicoController {

    @Autowired private DocumentoMedicoService documentoService;
    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private CirugiaRepository cirugiaRepository;
    @Autowired private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<DocumentoMedicoDetailDTO> findAll() {
        List<DocumentoMedicoEntity> docs = documentoService.getDocumentos();
        return modelMapper.map(docs, new TypeToken<List<DocumentoMedicoDetailDTO>>(){}.getType());
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DocumentoMedicoDetailDTO findOne(@PathVariable Long id) throws EntityNotFoundException {
        DocumentoMedicoEntity entity = documentoService.getDocumento(id);
        return modelMapper.map(entity, DocumentoMedicoDetailDTO.class);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoMedicoDTO create(@RequestBody DocumentoMedicoDTO dto)
            throws EntityNotFoundException, IllegalOperationException {

        DocumentoMedicoEntity entity = modelMapper.map(dto, DocumentoMedicoEntity.class);

        // Paciente (OBLIGATORIO en la entidad)
        if (dto.getPacienteId() == null)
            throw new IllegalOperationException("El pacienteId es obligatorio");
        PacienteEntity paciente = pacienteRepository.findById(dto.getPacienteId())
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado"));
        entity.setPaciente(paciente);

        // Cirugía (OPCIONAL)
        if (dto.getCirugiaId() != null) {
            CirugiaEntity cirugia = cirugiaRepository.findById(dto.getCirugiaId())
                    .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));
            entity.setCirugia(cirugia);
        } else {
            entity.setCirugia(null);
        }

        DocumentoMedicoEntity created = documentoService.createDocumento(entity);

        DocumentoMedicoDTO out = modelMapper.map(created, DocumentoMedicoDTO.class);
        out.setPacienteId(created.getPaciente() != null ? created.getPaciente().getId() : null);
        out.setCirugiaId(created.getCirugia() != null ? created.getCirugia().getId() : null);
        return out;
    }

    @PutMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.OK)
    public DocumentoMedicoDTO update(@PathVariable Long id, @RequestBody DocumentoMedicoDTO dto)
            throws EntityNotFoundException, IllegalOperationException {

        DocumentoMedicoEntity entity = modelMapper.map(dto, DocumentoMedicoEntity.class);

        if (dto.getPacienteId() == null)
            throw new IllegalOperationException("El pacienteId es obligatorio");
        PacienteEntity paciente = pacienteRepository.findById(dto.getPacienteId())
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado"));
        entity.setPaciente(paciente);

        if (dto.getCirugiaId() != null) {
            CirugiaEntity cirugia = cirugiaRepository.findById(dto.getCirugiaId())
                    .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));
            entity.setCirugia(cirugia);
        } else {
            entity.setCirugia(null);
        }

        DocumentoMedicoEntity updated = documentoService.updateDocumento(id, entity);

        DocumentoMedicoDTO out = modelMapper.map(updated, DocumentoMedicoDTO.class);
        out.setPacienteId(updated.getPaciente() != null ? updated.getPaciente().getId() : null);
        out.setCirugiaId(updated.getCirugia() != null ? updated.getCirugia().getId() : null);
        return out;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        documentoService.deleteDocumento(id);
    }
}

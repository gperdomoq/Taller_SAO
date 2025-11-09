package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.RegistroEstadoDetailDTO.EnfermeraDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.RegistroEstadoEnfermeraService;

@RestController
@RequestMapping("/registros-estado/{registroId}/enfermera")
public class RegistroEstadoEnfermeraController {

    @Autowired private RegistroEstadoEnfermeraService service;
    @Autowired private ModelMapper modelMapper;

    /** POST: asociar una enfermera existente al registro */
    @PostMapping("/{enfermeraId}")
    @ResponseStatus(HttpStatus.OK)
    public EnfermeraDTO add(@PathVariable Long registroId, @PathVariable Long enfermeraId)
            throws EntityNotFoundException {
        EnfermeraEntity e = service.addEnfermeraToRegistro(registroId, enfermeraId);
        return modelMapper.map(e, EnfermeraDTO.class);
    }

    /** GET: obtener la enfermera del registro */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public EnfermeraDTO get(@PathVariable Long registroId) throws EntityNotFoundException {
        EnfermeraEntity e = service.getEnfermeraByRegistro(registroId);
        return modelMapper.map(e, EnfermeraDTO.class);
    }

    /** PUT: reemplazar la enfermera asociada */
    @PutMapping("/{enfermeraId}")
    @ResponseStatus(HttpStatus.OK)
    public EnfermeraDTO replace(@PathVariable Long registroId, @PathVariable Long enfermeraId)
            throws EntityNotFoundException {
        EnfermeraEntity e = service.replaceEnfermera(registroId, enfermeraId);
        return modelMapper.map(e, EnfermeraDTO.class);
    }

    /** DELETE: desasociar */
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long registroId) throws EntityNotFoundException {
        service.removeEnfermeraFromRegistro(registroId);
    }
}


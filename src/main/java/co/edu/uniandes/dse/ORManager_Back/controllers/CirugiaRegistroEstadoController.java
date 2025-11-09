package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.RegistroEstadoDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.RegistroEstadoDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.CirugiaRegistroEstadoService;

@RestController
@RequestMapping("/cirugias/{cirugiaId}/registros-estado")
public class CirugiaRegistroEstadoController {

    @Autowired private CirugiaRegistroEstadoService service;
    @Autowired private ModelMapper modelMapper;

    /** POST: asociar un registro existente a la cirugía */
    @PostMapping("/{registroId}")
    @ResponseStatus(HttpStatus.OK)
    public RegistroEstadoDTO add(@PathVariable Long cirugiaId, @PathVariable Long registroId)
            throws EntityNotFoundException {
        RegistroEstadoEntity r = service.addRegistroToCirugia(cirugiaId, registroId);
        return modelMapper.map(r, RegistroEstadoDTO.class);
    }

    /** GET: listar el historial de la cirugía (ordenado por fecha ASC en el servicio) */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<RegistroEstadoDetailDTO> list(@PathVariable Long cirugiaId)
            throws EntityNotFoundException {
        List<RegistroEstadoEntity> regs = service.getRegistrosByCirugia(cirugiaId);
        return modelMapper.map(regs, new TypeToken<List<RegistroEstadoDetailDTO>>(){}.getType());
    }

    /** PUT: reemplazar por una nueva lista de IDs (body = lista de IDs) */
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public List<RegistroEstadoDTO> replace(@PathVariable Long cirugiaId, @RequestBody List<Long> registroIds)
            throws EntityNotFoundException {
        List<RegistroEstadoEntity> list = service.replaceRegistros(cirugiaId, registroIds);
        return modelMapper.map(list, new TypeToken<List<RegistroEstadoDTO>>(){}.getType());
    }

    /** DELETE: remover un registro específico del historial de la cirugía */
    @DeleteMapping("/{registroId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long cirugiaId, @PathVariable Long registroId)
            throws EntityNotFoundException {
        service.removeRegistroFromCirugia(cirugiaId, registroId);
    }
}

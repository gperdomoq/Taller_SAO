package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.ExamenDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.ExamenService;
import co.edu.uniandes.dse.ORManager_Back.services.HistoriaClinicaExamenService;


@RestController
@RequestMapping("/historias-clinicas")
public class HistoriaClinicaExamenController {


    @Autowired private HistoriaClinicaExamenService service;
    @Autowired private ExamenService examenService;
    @Autowired private ModelMapper modelMapper;


    // Asocia un examen existente a una historia clinica
    @PostMapping("/{historiaId}/examenes/{examenId}")
    @ResponseStatus(HttpStatus.OK)
    public ExamenDTO add(@PathVariable Long historiaId, @PathVariable Long examenId)
        throws EntityNotFoundException {
        return modelMapper.map(service.addExamen(historiaId, examenId), ExamenDTO.class);
    }

    // Busca y lista todos los examenes asociados a una historia clinica
    @GetMapping("/{historiaId}/examenes")
    @ResponseStatus(HttpStatus.OK)
    public List<ExamenDTO> list(@PathVariable Long historiaId) throws EntityNotFoundException {
        return service.getExamenes(historiaId).stream()
            .map(x -> modelMapper.map(x, ExamenDTO.class))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    // Busca un examen asociado a una historia clinica por su ID
    @GetMapping("/{historiaId}/examenes/{examenId}")
    @ResponseStatus(HttpStatus.OK)
    public ExamenDTO get(@PathVariable Long historiaId, @PathVariable Long examenId)
        throws EntityNotFoundException {
        var entity = service.getExamenes(historiaId).stream()
            .filter(x -> x.getId().equals(examenId))
            .findFirst()
            .orElseThrow(() -> new EntityNotFoundException(
                "El examen " + examenId + " no está asociado a la historia " + historiaId));
        return modelMapper.map(entity, ExamenDTO.class);
    }

    // Reemplaza los examenes asociados a una historia clinica
    @PutMapping("/{historiaId}/examenes")
    @ResponseStatus(HttpStatus.OK)
    public List<ExamenDTO> replace(@PathVariable Long historiaId, @RequestBody List<Long> examenIds)
        throws EntityNotFoundException {
        List<ExamenEntity> examenes = new ArrayList<>();
        for (Long id : examenIds) {
        examenes.add(examenService.getExamen(id));
        }
        return service.replaceExamenes(historiaId, examenes).stream()
            .map(x -> modelMapper.map(x, ExamenDTO.class))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    // Desasocia un examen existente de una historia clinica
    @DeleteMapping("/{historiaId}/examenes/{examenId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long historiaId, @PathVariable Long examenId)
        throws EntityNotFoundException {
        service.removeExamen(historiaId, examenId);
    }
}
package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.HistoriaClinicaDTO;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.ExamenService;
import co.edu.uniandes.dse.ORManager_Back.services.HistoriaClinicaExamenService;
import co.edu.uniandes.dse.ORManager_Back.services.HistoriaClinicaService;


@RestController
@RequestMapping("/examenes/{examenId}/historiaClinica")
public class ExamenHistoriaClinicaController {


    @Autowired private ExamenService examenService;
    @Autowired private HistoriaClinicaService historiaService;
    @Autowired private HistoriaClinicaExamenService historiaExamenService;
    @Autowired private ModelMapper modelMapper;

    // Obtiene la historia clinica asociada a un examen
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public HistoriaClinicaDTO getHistoria(@PathVariable Long examenId)
        throws EntityNotFoundException {
        var examen = examenService.getExamen(examenId);
        var historia = examen.getHistoriaClinica();
        if (historia == null) throw new EntityNotFoundException("El examen no tiene historia asociada");
        return modelMapper.map(historia, HistoriaClinicaDTO.class);
    }

    // Asocia una historia clinica existente a un examen
    @PutMapping("/{historiaId}")
    @ResponseStatus(HttpStatus.OK)
    public HistoriaClinicaDTO replaceHistoria(@PathVariable Long examenId, @PathVariable Long historiaId)
        throws EntityNotFoundException {
        var examen = examenService.getExamen(examenId);
        var actual = examen.getHistoriaClinica();
        if (actual != null && !actual.getId().equals(historiaId)) {
        historiaExamenService.removeExamen(actual.getId(), examenId);
        }
        historiaExamenService.addExamen(historiaId, examenId);
        return modelMapper.map(historiaService.getHistoriaClinica(historiaId), HistoriaClinicaDTO.class);
    }

    // Desasocia un examen existente de una historia clinica
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeHistoria(@PathVariable Long examenId)
        throws EntityNotFoundException {
        var examen = examenService.getExamen(examenId);
        var actual = examen.getHistoriaClinica();
        if (actual == null) return;
        historiaExamenService.removeExamen(actual.getId(), examenId);
    }
}
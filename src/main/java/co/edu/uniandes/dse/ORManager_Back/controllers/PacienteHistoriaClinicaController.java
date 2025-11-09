package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.HistoriaClinicaDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.HistoriaClinicaDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.PacienteHistoriaClinicaService;


@RestController
@RequestMapping("/pacientes/{pacienteId}/historia")
public class PacienteHistoriaClinicaController {

    @Autowired
    private PacienteHistoriaClinicaService pacienteHistoriaService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/{historiaId}")
    public HistoriaClinicaDTO setHistoria(@PathVariable Long pacienteId, @PathVariable Long historiaId) throws EntityNotFoundException {
        HistoriaClinicaEntity entity = pacienteHistoriaService.setHistoria(pacienteId, historiaId);
        return modelMapper.map(entity, HistoriaClinicaDTO.class);
    }

    @GetMapping
    public HistoriaClinicaDetailDTO getHistoria(@PathVariable Long pacienteId) throws EntityNotFoundException {
        HistoriaClinicaEntity entity = pacienteHistoriaService.getHistoria(pacienteId);
        return modelMapper.map(entity, HistoriaClinicaDetailDTO.class);
    }

    @DeleteMapping
    public void removeHistoria(@PathVariable Long pacienteId) throws EntityNotFoundException {
        pacienteHistoriaService.removeHistoria(pacienteId);
    }
}


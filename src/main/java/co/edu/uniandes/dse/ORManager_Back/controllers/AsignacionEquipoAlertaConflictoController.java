package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.ORManager_Back.dto.AlertaConflictoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.AlertaConflictoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.AsignacionEquipoAlertaConflictoService;

@RestController
@RequestMapping("/asignaciones/{asignacionId}/alertas")
public class AsignacionEquipoAlertaConflictoController {

    @Autowired
    private AsignacionEquipoAlertaConflictoService asignacionEquipoAlertaConflictoService;

    @Autowired
    private ModelMapper modelMapper; 

    /**
     * Asocia una alerta a una asignación de equipo
     */
    @PostMapping("/{alertaId}")
    @ResponseStatus(HttpStatus.OK)
    public AlertaConflictoDTO createAlerta(@PathVariable Long asignacionId,
            @RequestBody AlertaConflictoDTO alertaDTO) throws EntityNotFoundException {

        AlertaConflictoEntity alertaEntity = modelMapper.map(alertaDTO, AlertaConflictoEntity.class);
        AlertaConflictoEntity saved = asignacionEquipoAlertaConflictoService.createAlertaForAsignacion(asignacionId, alertaEntity);
        return modelMapper.map(saved, AlertaConflictoDTO.class);
    }
    
    /**
     * Obtiene todas las alertas asociadas a una asignación
     */
    @GetMapping
    public List<AlertaConflictoDTO> getAlertas(
            @PathVariable Long asignacionId) throws EntityNotFoundException {

        List<AlertaConflictoEntity> alertas = asignacionEquipoAlertaConflictoService.getAlertasByAsignacion(asignacionId);
        return alertas.stream()
                .map(alerta -> modelMapper.map(alerta, AlertaConflictoDTO.class))
                .toList();
    }

    /**
     * Obtiene una alerta específica de una asignación
     */
    @GetMapping("/{alertaId}")
    public AlertaConflictoDTO getAlerta(
            @PathVariable Long asignacionId,
            @PathVariable Long alertaId) throws EntityNotFoundException {

        AlertaConflictoEntity alerta = asignacionEquipoAlertaConflictoService
                .getAlertaByAsignacion(asignacionId, alertaId);

        return modelMapper.map(alerta, AlertaConflictoDTO.class);
    }

    /**
     * Reemplaza todas las alertas de una asignación
     */
    @PutMapping
    public List<AlertaConflictoDTO> replaceAlertas(@PathVariable Long asignacionId,
            @RequestBody List<AlertaConflictoDTO> nuevasAlertasDTO) throws EntityNotFoundException {

        List<AlertaConflictoEntity> nuevasAlertas = nuevasAlertasDTO.stream()
                .map(dto -> modelMapper.map(dto, AlertaConflictoEntity.class))
                .toList();

        List<AlertaConflictoEntity> updated = asignacionEquipoAlertaConflictoService.replaceAlertas(asignacionId, nuevasAlertas);

        return updated.stream()
                .map(entity -> modelMapper.map(entity, AlertaConflictoDTO.class))
                .toList();
    }

    /**
     * Elimina una alerta de una asignación
     */
    @DeleteMapping("/{alertaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAlerta(
            @PathVariable Long asignacionId,
            @PathVariable Long alertaId) throws EntityNotFoundException {

        asignacionEquipoAlertaConflictoService.removeAlertaFromAsignacion(asignacionId, alertaId);
    }
}









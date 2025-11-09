package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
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

import co.edu.uniandes.dse.ORManager_Back.dto.AsignacionEquipoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.EquipoAsignacionEquipoService;

@RestController
@RequestMapping("/equipos/{equipoId}/asignaciones")
public class EquipoAsignacionEquipoController {

    @Autowired
    private EquipoAsignacionEquipoService equipoAsignacionService;

    @Autowired
    private ModelMapper modelMapper;

    // Crear una nueva asignación para un equipo
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AsignacionEquipoDTO addAsignacion(@PathVariable Long equipoId, @RequestBody AsignacionEquipoDTO asignacionDTO)
        throws EntityNotFoundException {
        AsignacionEquipoEntity entity = modelMapper.map(asignacionDTO, AsignacionEquipoEntity.class);
        AsignacionEquipoEntity nueva = equipoAsignacionService.addAsignacion(equipoId, entity);
        return modelMapper.map(nueva, AsignacionEquipoDTO.class);
    }

    // Obtener todas las asignaciones de un equipo
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<AsignacionEquipoDTO> getAsignaciones(@PathVariable Long equipoId) throws EntityNotFoundException {
        List<AsignacionEquipoEntity> list = equipoAsignacionService.getAsignaciones(equipoId);
        return modelMapper.map(list, new TypeToken<List<AsignacionEquipoDTO>>() {}.getType());
    }

    // Obtener una asignación específica de un equipo
    @GetMapping("/{asignacionId}")
    @ResponseStatus(HttpStatus.OK)
    public AsignacionEquipoDTO getAsignacion(@PathVariable Long equipoId, @PathVariable Long asignacionId) throws EntityNotFoundException {
        AsignacionEquipoEntity entity = equipoAsignacionService.getAsignacion(equipoId, asignacionId);
        return modelMapper.map(entity, AsignacionEquipoDTO.class);
    }

    // Actualizar una asignación de un equipo
    @PutMapping("/{asignacionId}")
    @ResponseStatus(HttpStatus.OK)
    public AsignacionEquipoDTO updateAsignacion(@PathVariable Long equipoId,
            @PathVariable Long asignacionId,@RequestBody AsignacionEquipoDTO asignacionDTO) 
            throws EntityNotFoundException, IllegalOperationException {
        
        AsignacionEquipoEntity asignacionEntity = modelMapper.map(asignacionDTO, AsignacionEquipoEntity.class);
        AsignacionEquipoEntity updated = equipoAsignacionService.updateAsignacion(equipoId, asignacionId, asignacionEntity);
        
        return modelMapper.map(updated, AsignacionEquipoDTO.class);
    }

    // Eliminar una asignación de un equipo
    @DeleteMapping("/{asignacionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeAsignacion(@PathVariable Long equipoId, @PathVariable Long asignacionId) throws EntityNotFoundException {
        equipoAsignacionService.removeAsignacion(equipoId, asignacionId);
    }
}


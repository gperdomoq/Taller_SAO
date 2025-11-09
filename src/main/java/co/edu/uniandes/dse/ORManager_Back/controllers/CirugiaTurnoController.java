package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;
import java.util.stream.Collectors;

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

import co.edu.uniandes.dse.ORManager_Back.dto.TurnoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.CirugiaTurnoService;

@RestController
@RequestMapping("/cirugias/{cirugiaId}/turnos")
public class CirugiaTurnoController {

    @Autowired
    private CirugiaTurnoService cirugiaTurnoService;

    @Autowired
    private ModelMapper modelMapper;

    // Asignar un turno a una cirugía
    @PostMapping("/{turnoId}")
    @ResponseStatus(HttpStatus.OK)
    public TurnoDTO addTurno(@PathVariable Long cirugiaId, @PathVariable Long turnoId)
            throws EntityNotFoundException, IllegalOperationException {
        TurnoEntity turno = cirugiaTurnoService.addTurno(cirugiaId, turnoId);
        return modelMapper.map(turno, TurnoDTO.class);
    }

    // Listar todos los turnos de una cirugía
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<TurnoDTO> getTurnos(@PathVariable Long cirugiaId) throws EntityNotFoundException {
        return cirugiaTurnoService.getTurnos(cirugiaId)
                .stream()
                .map(turno -> modelMapper.map(turno, TurnoDTO.class))
                .collect(Collectors.toList());
    }

    // Obtener un turno específico asociado a una cirugía
    @GetMapping("/{turnoId}")
    @ResponseStatus(HttpStatus.OK)
    public TurnoDTO getTurno(@PathVariable Long cirugiaId, @PathVariable Long turnoId)
            throws EntityNotFoundException, IllegalOperationException {
        TurnoEntity turno = cirugiaTurnoService.getTurno(cirugiaId, turnoId);
        return modelMapper.map(turno, TurnoDTO.class);
    }

    // Reemplazar la lista de turnos de una cirugía
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public List<TurnoDTO> replaceTurnos(@PathVariable Long cirugiaId, @RequestBody List<TurnoDTO> turnosDTO)
            throws EntityNotFoundException, IllegalOperationException {
        List<TurnoEntity> turnos = turnosDTO.stream()
                .map(dto -> modelMapper.map(dto, TurnoEntity.class))
                .collect(Collectors.toList());
        return cirugiaTurnoService.replaceTurnos(cirugiaId, turnos)
                .stream()
                .map(t -> modelMapper.map(t, TurnoDTO.class))
                .collect(Collectors.toList());
    }

    // Eliminar un turno de una cirugía
    @DeleteMapping("/{turnoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeTurno(@PathVariable Long cirugiaId, @PathVariable Long turnoId)
            throws EntityNotFoundException {
        cirugiaTurnoService.removeTurno(cirugiaId, turnoId);
    }
}

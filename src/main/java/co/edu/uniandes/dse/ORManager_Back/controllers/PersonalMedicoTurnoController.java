package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.TurnoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.PersonalMedicoTurnoService;

@RestController
@RequestMapping("/personalMedico/{personalMedicoId}/turnos")
public class PersonalMedicoTurnoController {

    @Autowired
    private PersonalMedicoTurnoService personalMedicoTurnoService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/{turnoId}")
    public TurnoDTO addTurnoToPersonalMedico(@PathVariable Long turnoId, @PathVariable Long personalMedicoId) 
        throws EntityNotFoundException, IllegalOperationException {
        TurnoEntity entity = personalMedicoTurnoService.addTurnoToPersonalMedico(turnoId, personalMedicoId);
        return modelMapper.map(entity, TurnoDTO.class);
    }

    @GetMapping
    public TurnoDTO getTurnoByPersonalMedico(@PathVariable Long personalMedicoId, @PathVariable Long turnoId) 
        throws EntityNotFoundException, IllegalOperationException {
        TurnoEntity entity = personalMedicoTurnoService.getTurnoByPersonalMedico(personalMedicoId, turnoId);
        return modelMapper.map(entity, TurnoDTO.class);
    }

    @GetMapping("/{turnoId}")
    public TurnoDTO getTurnosByPersonalMedico(@PathVariable Long personalMedicoId) 
        throws EntityNotFoundException, IllegalOperationException {
        List<TurnoEntity> entity = personalMedicoTurnoService.getTurnosByPersonalMedico(personalMedicoId);
        return modelMapper.map(entity, TurnoDTO.class);
    }

    @DeleteMapping("/{turnoId}")
    public void removeTurnoFromPersonalMedico(@PathVariable Long personalMedicoId, @PathVariable Long turnoId) throws EntityNotFoundException {
        personalMedicoTurnoService.removeTurnoFromPersonalMedico(personalMedicoId, turnoId);
    }
}

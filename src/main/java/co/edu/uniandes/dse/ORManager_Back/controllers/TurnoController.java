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

import co.edu.uniandes.dse.ORManager_Back.dto.TurnoDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.TurnoDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonalMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.PersonalMedicoService;
import co.edu.uniandes.dse.ORManager_Back.services.TurnoService;

@RestController
@RequestMapping("/turnos")
public class TurnoController {

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PersonalMedicoService personalMedicoService;

    /**
	 * Busca y devuelve todos los turnos que existen en la aplicacion.
	 */
    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<TurnoDetailDTO> findAll() {
        List<TurnoEntity> turnos = turnoService.getTurnos();
        return modelMapper.map(turnos, new TypeToken<List<TurnoDetailDTO>>(){
        }.getType());        
    }

    /**
	 * Busca el turno con el id asociado recibido en la URL y lo devuelve.
	 */
    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public TurnoDetailDTO findOne(@PathVariable Long id) throws EntityNotFoundException {
        TurnoEntity turnoEntity = turnoService.getTurno(id);
        return modelMapper.map(turnoEntity, TurnoDetailDTO.class);
    }

    /**
	 * Crea un nuevo turno con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa un objeto identico con un id auto-generado por la base
	 * de datos.
	 */
    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public TurnoDTO create(@RequestBody TurnoDTO turnoDTO) throws IllegalOperationException, EntityNotFoundException {
        TurnoEntity turnoEntity = modelMapper.map(turnoDTO, TurnoEntity.class);
        if (turnoDTO.getPersonalMedico() != null && turnoDTO.getPersonalMedico().getId() != null) {
            PersonalMedicoEntity personal = personalMedicoService.getPersonalMedico(
                turnoDTO.getPersonalMedico().getId()
            );
            turnoEntity.setPersonalMedico(personal);
        }
        TurnoEntity savedTurno = turnoService.createTurno(turnoEntity);
        return modelMapper.map(savedTurno, TurnoDTO.class);
    }

    /**
	 * Actualiza el turno con el id recibido en la URL con la información que se
	 * recibe en el cuerpo de la petición.
	 */
    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public TurnoDTO update(@PathVariable Long id, @RequestBody TurnoDTO turnoDTO)
            throws EntityNotFoundException, IllegalOperationException {
		TurnoEntity turnoEntity = turnoService.updateTurno(id, modelMapper.map(turnoDTO, TurnoEntity.class));
		return modelMapper.map(turnoEntity, TurnoDTO.class);
    }

    /**
	 * Borra el turno con el id asociado recibido en la URL.
	 */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        turnoService.deleteTurno(id);
    }
    
}

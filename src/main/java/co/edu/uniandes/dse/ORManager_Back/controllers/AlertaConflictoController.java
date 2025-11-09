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

import co.edu.uniandes.dse.ORManager_Back.dto.AlertaConflictoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.AlertaConflictoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.AlertaConflictoService;

@RestController
@RequestMapping("/alertaConflictos")
public class AlertaConflictoController {
    
    @Autowired
    private AlertaConflictoService alertaConflictoService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Busca y devuelve todas las alertas de conflicto que existen en la aplicacion.
	 */
    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<AlertaConflictoDTO> findAll() {
        List<AlertaConflictoEntity> alertas = alertaConflictoService.getAlertas();
        return modelMapper.map(alertas, new TypeToken<List<AlertaConflictoDTO>>(){
        }.getType());        
    }

    /**
	 * Busca la alerta de conflicto con el id asociado recibido en la URL y lo devuelve.
	 */
    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public AlertaConflictoDTO findOne(@PathVariable Long id) throws EntityNotFoundException {
        AlertaConflictoEntity alertaConflictoEntity = alertaConflictoService.getAlerta(id);
        return modelMapper.map(alertaConflictoEntity, AlertaConflictoDTO.class);
    }

    /**
	 * Crea una nueva alerta de conflicto con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa un objeto identico con un id auto-generado por la base
	 * de datos.
	 */
    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public AlertaConflictoDTO create(@RequestBody AlertaConflictoDTO alertaConflictoDTO) throws IllegalOperationException, EntityNotFoundException {
        AlertaConflictoEntity alertaConflictoEntity = alertaConflictoService.createAlerta(modelMapper.map(alertaConflictoDTO, AlertaConflictoEntity.class));
        return modelMapper.map(alertaConflictoEntity, AlertaConflictoDTO.class);
    }

    /**
	 * Actualiza la alerta de conflicto con el id recibido en la URL con la información que se
	 * recibe en el cuerpo de la petición.
	 */
    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public AlertaConflictoDTO update(@PathVariable Long id, @RequestBody AlertaConflictoDTO alertaConflictoDTO)
            throws EntityNotFoundException, IllegalOperationException {
		AlertaConflictoEntity alertaConflictoEntity = alertaConflictoService.updateAlerta(id, modelMapper.map(alertaConflictoDTO, AlertaConflictoEntity.class));
		return modelMapper.map(alertaConflictoEntity, AlertaConflictoDTO.class);
    }

    /**
	 * Borra la alerta de conflicto con el id asociado recibido en la URL.
	 */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException{
        alertaConflictoService.deleteAlerta(id);
    }
    
}

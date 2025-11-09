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
import co.edu.uniandes.dse.ORManager_Back.services.AsignacionEquipoService;

@RestController
@RequestMapping("/asignacionEquipos")
public class AsignacionEquipoController {
    
    @Autowired
    private AsignacionEquipoService asignacionEquipoService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Busca y devuelve todas las asignaciones de equipos que existen en la aplicacion.
	 */
    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<AsignacionEquipoDTO> findAll() {
        List<AsignacionEquipoEntity> alertas = asignacionEquipoService.getAsignaciones();
        return modelMapper.map(alertas, new TypeToken<List<AsignacionEquipoDTO>>(){
        }.getType());        
    }

    /**
	 * Busca la asignacion de equipo con el id asociado recibido en la URL y lo devuelve.
	 */
    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public AsignacionEquipoDTO findOne(@PathVariable Long id) throws EntityNotFoundException {
        AsignacionEquipoEntity asignacionEquipoEntity = asignacionEquipoService.getAsignacion(id);
        return modelMapper.map(asignacionEquipoEntity, AsignacionEquipoDTO.class);
    }

    /**
	 * Crea una nueva asignacion de equipo con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa un objeto identico con un id auto-generado por la base
	 * de datos.
	 */
    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public AsignacionEquipoDTO create(@RequestBody AsignacionEquipoDTO asignacionEquipoDTO) throws IllegalOperationException, EntityNotFoundException {
        AsignacionEquipoEntity asignacionEquipoEntity = asignacionEquipoService.createAsignacion(modelMapper.map(asignacionEquipoDTO, AsignacionEquipoEntity.class));
        return modelMapper.map(asignacionEquipoEntity, AsignacionEquipoDTO.class);
    }

    /**
	 * Actualiza la asignacion de equipo con el id recibido en la URL con la información que se
	 * recibe en el cuerpo de la petición.
	 */
    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public AsignacionEquipoDTO update(@PathVariable Long id, @RequestBody AsignacionEquipoDTO asignacionEquipoDTO)
            throws EntityNotFoundException, IllegalOperationException {
		AsignacionEquipoEntity asignacionEquipoEntity = asignacionEquipoService.updateAsignacion(id, modelMapper.map(asignacionEquipoDTO, AsignacionEquipoEntity.class));
		return modelMapper.map(asignacionEquipoEntity, AsignacionEquipoDTO.class);
    }

    /**
	 * Borra la asignacion de equipo con el id asociado recibido en la URL.
	 */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        asignacionEquipoService.deleteAsignacion(id);
    }
}

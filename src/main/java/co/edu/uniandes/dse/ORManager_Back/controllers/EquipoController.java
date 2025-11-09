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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.ORManager_Back.dto.EquipoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.EquipoService;

@RestController
@RequestMapping("/equipos")
public class EquipoController {
    
    @Autowired
    private EquipoService equipoService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Busca y devuelve todos los equipos que existen en la aplicacion.
	 */
    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<EquipoDTO> findAll() {
        List<EquipoEntity> alertas = equipoService.getEquipos();
        return modelMapper.map(alertas, new TypeToken<List<EquipoDTO>>(){
        }.getType());        
    }

    /**
	 * Busca el equipo con el id asociado recibido en la URL y lo devuelve.
	 */
    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public EquipoDTO findOne(@PathVariable Long id) throws EntityNotFoundException {
        EquipoEntity equipoEntity = equipoService.getEquipo(id);
        return modelMapper.map(equipoEntity, EquipoDTO.class);
    }

    /**
     * Busca un equipo por su nombre exacto.
     */
    @GetMapping("/nombre/{nombre}")
    @ResponseStatus(code = HttpStatus.OK)
    public List<EquipoDTO> findByNombre(@PathVariable String nombre) {
        List<EquipoEntity> equipos = equipoService.getEquiposPorNombre(nombre);
        return modelMapper.map(equipos, new TypeToken<List<EquipoDTO>>(){}.getType());
    }

    /**
     * Busca equipos que contengan en su nombre el filtro.
     */
    @GetMapping("/buscar")
    @ResponseStatus(code = HttpStatus.OK)
    public List<EquipoDTO> buscar(@RequestParam String filtro) {
        List<EquipoEntity> equipos = equipoService.buscarEquipos(filtro);
        return modelMapper.map(equipos, new TypeToken<List<EquipoDTO>>(){}.getType());
    }


    /**
	 * Crea un nuevo equipo con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa un objeto identico con un id auto-generado por la base
	 * de datos.
	 */
    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public EquipoDTO create(@RequestBody EquipoDTO equipoDTO) throws IllegalOperationException {
        EquipoEntity equipoEntity = equipoService.createEquipo(modelMapper.map(equipoDTO, EquipoEntity.class));
        return modelMapper.map(equipoEntity, EquipoDTO.class);
    }

    /**
	 * Actualiza el equipo con el id recibido en la URL con la información que se
	 * recibe en el cuerpo de la petición.
	 */
    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public EquipoDTO update(@PathVariable Long id, @RequestBody EquipoDTO asignacionEquipoDTO)
            throws EntityNotFoundException, IllegalOperationException {
		EquipoEntity equipoEntity = equipoService.updateEquipo(id, modelMapper.map(asignacionEquipoDTO, EquipoEntity.class)
);
		return modelMapper.map(equipoEntity, EquipoDTO.class);
    }

    /**
	 * Borra el equipo con el id asociado recibido en la URL.
	 */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException{
        equipoService.deleteEquipo(id);
    }
}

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

import co.edu.uniandes.dse.ORManager_Back.dto.QuirofanoDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.QuirofanoDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.QuirofanoService;

@RestController
@RequestMapping("/quirofanos")
public class QuirofanoController {

    @Autowired
    private QuirofanoService quirofanoService;

    @Autowired
    private ModelMapper modelMapper;

    /**
	 * Busca y devuelve todos los quirofanos que existen en la aplicacion.
	 */
    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<QuirofanoDetailDTO> findAll() {
    List<QuirofanoEntity> quirofanos = quirofanoService.getQuirofanos();
    return modelMapper.map(quirofanos, new TypeToken<List<QuirofanoDetailDTO>>(){
        }.getType());
    }

    /**
	 * Busca el quirofano con el id asociado recibido en la URL y lo devuelve.
	 */
    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public QuirofanoDetailDTO findOne(@PathVariable Long id) throws EntityNotFoundException {
        QuirofanoEntity quirofanoEntity = quirofanoService.getQuirofano(id);
        return modelMapper.map(quirofanoEntity, QuirofanoDetailDTO.class);
    }

    /**
	 * Crea un nuevo quirofano con la informacion que se recibe en el cuerpo de la
	 * petición y se regresa un objeto identico con un id auto-generado por la base
	 * de datos.
	 */
    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public QuirofanoDTO create(@RequestBody QuirofanoDTO quirofanoDTO) throws IllegalOperationException {
        QuirofanoEntity quirofanoEntity = quirofanoService.createQuirofano(modelMapper.map(quirofanoDTO, QuirofanoEntity.class));
        return modelMapper.map(quirofanoEntity, QuirofanoDTO.class);
    }

    /**
	 * Actualiza el quirofano con el id recibido en la URL con la información que se
	 * recibe en el cuerpo de la petición.
	 */
    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public QuirofanoDTO update(@PathVariable Long id, @RequestBody QuirofanoDTO quirofanoDTO)
            throws EntityNotFoundException, IllegalOperationException {
		QuirofanoEntity quirofanoEntity = quirofanoService.updateQuirofano(id, modelMapper.map(quirofanoDTO, QuirofanoEntity.class));
		return modelMapper.map(quirofanoEntity, QuirofanoDTO.class);
    }

    /**
	 * Borra el quirofano con el id asociado recibido en la URL.
	 */
    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException    {
        quirofanoService.deleteQuirofano(id);
    }

}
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

import co.edu.uniandes.dse.ORManager_Back.dto.PersonalApoyoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonalApoyoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.PersonalApoyoService;

@RestController
@RequestMapping("/personalApoyo")
public class PersonalApoyoController {

    @Autowired
    private PersonalApoyoService personalApoyoService;

    @Autowired
    private ModelMapper modelMapper;

    // Obtener todos los personal de apoyo
    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<PersonalApoyoDTO> findAll() {
        List<PersonalApoyoEntity> list = personalApoyoService.getAll();
        return modelMapper.map(list, new TypeToken<List<PersonalApoyoDTO>>(){}.getType());
    }

    // Obtener un personal de apoyo por ID
    @GetMapping("/{id}")
    public PersonalApoyoDTO findById(@PathVariable Long id) throws EntityNotFoundException {
        PersonalApoyoEntity entity = personalApoyoService.getById(id);
        return modelMapper.map(entity, PersonalApoyoDTO.class);
    }

    // Crear un nuevo personal de apoyo
    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public PersonalApoyoDTO create(@RequestBody PersonalApoyoDTO dto) throws IllegalOperationException {
        PersonalApoyoEntity entity = modelMapper.map(dto, PersonalApoyoEntity.class);
        entity = personalApoyoService.create(entity);
        return modelMapper.map(entity, PersonalApoyoDTO.class);
    }

    // Actualizar un personal de apoyo existente
    @PutMapping("/{id}")
    public PersonalApoyoDTO update(@PathVariable Long id, @RequestBody PersonalApoyoDTO dto) throws EntityNotFoundException {
        PersonalApoyoEntity entity = modelMapper.map(dto, PersonalApoyoEntity.class);
        entity = personalApoyoService.update(id, entity);
        return modelMapper.map(entity, PersonalApoyoDTO.class);
    }

    // Eliminar un personal de apoyo
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        personalApoyoService.delete(id);
    }
}

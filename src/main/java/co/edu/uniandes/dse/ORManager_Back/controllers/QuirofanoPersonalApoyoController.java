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
import co.edu.uniandes.dse.ORManager_Back.services.QuirofanoPersonalApoyoService;

@RestController
@RequestMapping("/quirofanos/{quirofanoId}/personalApoyo")
public class QuirofanoPersonalApoyoController {

    @Autowired
    private QuirofanoPersonalApoyoService quirofanoPersonalApoyoService;

    @Autowired
    private ModelMapper modelMapper;

    // Agregar un personal de apoyo a un quirófano
    @PostMapping("/{personalId}")
    @ResponseStatus(HttpStatus.CREATED)
    public PersonalApoyoDTO addPersonalToQuirofano(@PathVariable Long quirofanoId, @PathVariable Long personalId)
            throws EntityNotFoundException {
        PersonalApoyoEntity entity = quirofanoPersonalApoyoService.agregarPersonal(quirofanoId, personalId);
        return modelMapper.map(entity, PersonalApoyoDTO.class);
    }

    // Obtener todo el personal de un quirófano
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<PersonalApoyoDTO> getPersonalByQuirofano(@PathVariable Long quirofanoId) throws EntityNotFoundException {
        List<PersonalApoyoEntity> list = quirofanoPersonalApoyoService.obtenerPersonal(quirofanoId);
        return modelMapper.map(list, new TypeToken<List<PersonalApoyoDTO>>() {}.getType());
    }

    // Obtener un personal de apoyo específico de un quirófano
    @GetMapping("/{personalId}")
    @ResponseStatus(HttpStatus.OK)
    public PersonalApoyoDTO getPersonalFromQuirofano(@PathVariable Long quirofanoId,
            @PathVariable Long personalId) throws EntityNotFoundException, IllegalOperationException {

        PersonalApoyoEntity entity = quirofanoPersonalApoyoService.obtenerPersonal(quirofanoId, personalId);
        return modelMapper.map(entity, PersonalApoyoDTO.class);
    }

    // Reemplazar el personal de apoyo de un quirófano
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public List<PersonalApoyoDTO> replacePersonal(@PathVariable Long quirofanoId,
            @RequestBody List<PersonalApoyoDTO> personalDTOs) throws EntityNotFoundException {
        
        List<Long> ids = personalDTOs.stream().map(PersonalApoyoDTO::getId).toList();
        List<PersonalApoyoEntity> updated = quirofanoPersonalApoyoService.reemplazarPersonal(quirofanoId, ids);
        return modelMapper.map(updated, new TypeToken<List<PersonalApoyoDTO>>() {}.getType());
    }

    // Eliminar un personal de apoyo de un quirófano
    @DeleteMapping("/{personalId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removePersonal(@PathVariable Long quirofanoId, @PathVariable Long personalId) throws EntityNotFoundException {
        quirofanoPersonalApoyoService.eliminarPersonal(quirofanoId, personalId);
    }
}

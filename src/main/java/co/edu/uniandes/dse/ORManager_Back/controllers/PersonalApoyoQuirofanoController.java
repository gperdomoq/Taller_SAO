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
import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.PersonalApoyoQuirofanoService;

@RestController
@RequestMapping("/personalApoyo/{personalId}/quirofanos")
public class PersonalApoyoQuirofanoController {

    @Autowired
    private PersonalApoyoQuirofanoService personalApoyoQuirofanoService;

    @Autowired
    private ModelMapper modelMapper;

    // Agregar un quirófano a un personal de apoyo
    @PostMapping("/{quirofanoId}")
    @ResponseStatus(HttpStatus.CREATED)
    public QuirofanoDTO addQuirofanoToPersonal(@PathVariable Long personalId, @PathVariable Long quirofanoId)
            throws EntityNotFoundException {
        QuirofanoEntity entity = personalApoyoQuirofanoService.agregarQuirofano(personalId, quirofanoId);
        return modelMapper.map(entity, QuirofanoDTO.class);
    }

    // Obtener todos los quirófanos en los que participa un personal de apoyo
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<QuirofanoDTO> getQuirofanosByPersonal(@PathVariable Long personalId) throws EntityNotFoundException {
        List<QuirofanoEntity> list = personalApoyoQuirofanoService.obtenerQuirofanos(personalId);
        return modelMapper.map(list, new TypeToken<List<QuirofanoDTO>>() {}.getType());
    }

    // Obtener un quirófano específico asignado a un personal de apoyo
    @GetMapping("/{quirofanoId}")
    @ResponseStatus(HttpStatus.OK)
    public QuirofanoDTO getQuirofanoFromPersonal(@PathVariable Long personalId,
            @PathVariable Long quirofanoId) throws EntityNotFoundException, IllegalOperationException {

        QuirofanoEntity entity = personalApoyoQuirofanoService.obtenerQuirofano(personalId, quirofanoId);
        return modelMapper.map(entity, QuirofanoDTO.class);
    }

    // Reemplazar los quirófanos asignados a un personal de apoyo
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public List<QuirofanoDTO> replaceQuirofanos(@PathVariable Long personalId,
            @RequestBody List<QuirofanoDTO> quirofanoDTOs) throws EntityNotFoundException {
        
        List<QuirofanoEntity> entities = modelMapper.map(
            quirofanoDTOs, new TypeToken<List<QuirofanoEntity>>() {}.getType()
        );
        List<QuirofanoEntity> updated = personalApoyoQuirofanoService.reemplazarQuirofanos(personalId, entities);
        return modelMapper.map(updated, new TypeToken<List<QuirofanoDTO>>() {}.getType());
    }

    // Eliminar un quirófano asignado a un personal de apoyo
    @DeleteMapping("/{quirofanoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeQuirofano(@PathVariable Long personalId, @PathVariable Long quirofanoId) throws EntityNotFoundException {
        personalApoyoQuirofanoService.eliminarQuirofano(personalId, quirofanoId);
    }
}


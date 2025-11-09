package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.PersonaDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.PersonaService;

@RestController
@RequestMapping("/personas")
public class PersonaController {

    @Autowired
    private PersonaService personaService;
    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public PersonaDTO createPersona(@RequestBody PersonaDTO personaDTO) throws IllegalOperationException {
        PersonaEntity persona = modelMapper.map(personaDTO, PersonaEntity.class);
        PersonaEntity createdPersona = personaService.createPersona(persona);
        return modelMapper.map(createdPersona, PersonaDTO.class);
    }

    @GetMapping
    public ResponseEntity<List<PersonaDTO>> getPersonas() {
        List<PersonaEntity> personas = personaService.getPersonas();
        List<PersonaDTO> personasDTO = personas.stream().map(p -> modelMapper.map(p, PersonaDTO.class)).toList();
        return ResponseEntity.ok(personasDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonaDTO> getPersonaById(@PathVariable Long id) throws EntityNotFoundException{
        PersonaEntity persona = personaService.getPersona(id);
        PersonaDTO personaDTO = modelMapper.map(persona, PersonaDTO.class);
        return ResponseEntity.ok(personaDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonaDTO> updatePersona(@PathVariable Long id, @Valid @RequestBody PersonaDTO personaDTO) throws EntityNotFoundException, IllegalOperationException {
        PersonaEntity persona = modelMapper.map(personaDTO, PersonaEntity.class);
        PersonaEntity updated = personaService.updatePersona(id, persona);
        PersonaDTO response = modelMapper.map(updated, PersonaDTO.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePersona(@PathVariable Long id) throws EntityNotFoundException {
        personaService.deletePersona(id);
        return ResponseEntity.noContent().build();
    }
}

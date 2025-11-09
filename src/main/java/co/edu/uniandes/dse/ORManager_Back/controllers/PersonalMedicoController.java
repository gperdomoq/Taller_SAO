package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.PersonalMedicoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonalMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.PersonalMedicoService;

@RestController
@RequestMapping("/personalMedico")
public class PersonalMedicoController {

    @Autowired
    private PersonalMedicoService personalMedicoService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public PersonalMedicoDTO createPersonalMedico(@RequestBody PersonalMedicoDTO personalMedicoDTO) throws IllegalOperationException {
        PersonalMedicoEntity personalMedico = modelMapper.map(personalMedicoDTO, PersonalMedicoEntity.class);
        PersonalMedicoEntity createdPersonalMedico = personalMedicoService.createPersonalMedico(personalMedico);
        return modelMapper.map(createdPersonalMedico, PersonalMedicoDTO.class);
    }

    @GetMapping
    public ResponseEntity<List<PersonalMedicoDTO>> getPersonalMedico() {
        List<PersonalMedicoEntity> personalMedicoList = personalMedicoService.getPersonalMedico();
        List<PersonalMedicoDTO> personalMedicoDTOList = personalMedicoList.stream()
            .map(pm -> modelMapper.map(pm, PersonalMedicoDTO.class))
            .toList();
        return ResponseEntity.ok(personalMedicoDTOList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PersonalMedicoDTO> getPersonalMedicoById(@PathVariable Long id) throws EntityNotFoundException {
        PersonalMedicoEntity personalMedico = personalMedicoService.getPersonalMedico(id);
        PersonalMedicoDTO personalMedicoDTO = modelMapper.map(personalMedico, PersonalMedicoDTO.class);
        return ResponseEntity.ok(personalMedicoDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PersonalMedicoDTO> updatePersonalMedico(@PathVariable Long id, @Valid @RequestBody PersonalMedicoDTO personalMedicoDTO) throws EntityNotFoundException, IllegalOperationException {
        PersonalMedicoEntity personalMedico = modelMapper.map(personalMedicoDTO, PersonalMedicoEntity.class);
        PersonalMedicoEntity updatedPersonalMedico = personalMedicoService.updatePersonalMedico(id, personalMedico);
        PersonalMedicoDTO response = modelMapper.map(updatedPersonalMedico, PersonalMedicoDTO.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePersonalMedico(@PathVariable Long id) throws EntityNotFoundException {
        personalMedicoService.deletePersonalMedico(id);
        return ResponseEntity.noContent().build();
    }
}

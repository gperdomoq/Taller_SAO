package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.PacienteDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.PacienteDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.PacienteService;

@RestController
@RequestMapping("/pacientes")
public class PacienteController {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public PacienteDTO createPaciente(@RequestBody PacienteDTO dto) throws IllegalOperationException {
        PacienteEntity entity = modelMapper.map(dto, PacienteEntity.class);
        PacienteEntity saved = pacienteService.createPaciente(entity);
        return modelMapper.map(saved, PacienteDTO.class);
    }

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<PacienteDTO> getPacientes() {
        return pacienteService.getPacientes()
                .stream()
                .map(e -> modelMapper.map(e, PacienteDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public PacienteDetailDTO getPaciente(@PathVariable Long id) throws EntityNotFoundException {
        PacienteEntity entity = pacienteService.getPaciente(id);
        return modelMapper.map(entity, PacienteDetailDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public PacienteDTO updatePaciente(@PathVariable Long id, @RequestBody PacienteDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        PacienteEntity entity = modelMapper.map(dto, PacienteEntity.class);
        PacienteEntity updated = pacienteService.updatePaciente(id, entity);
        return modelMapper.map(updated, PacienteDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deletePaciente(@PathVariable Long id) throws EntityNotFoundException {
        pacienteService.deletePaciente(id);
    }
}


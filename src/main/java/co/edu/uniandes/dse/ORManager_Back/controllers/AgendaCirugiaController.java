package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.AgendaCirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.AgendaCirugiaDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.AgendaCirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.AgendaCirugiaService;

@RestController
@RequestMapping("/agendasCirugias")
public class AgendaCirugiaController {

    @Autowired
    private AgendaCirugiaService agendaService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public AgendaCirugiaDTO createAgenda(@RequestBody AgendaCirugiaDTO dto) throws IllegalOperationException {
        AgendaCirugiaEntity entity = modelMapper.map(dto, AgendaCirugiaEntity.class);
        AgendaCirugiaEntity saved = agendaService.createAgenda(entity);
        return modelMapper.map(saved, AgendaCirugiaDTO.class);
    }

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<AgendaCirugiaDTO> getAgendas() {
        return agendaService.getAgendas()
                .stream()
                .map(e -> modelMapper.map(e, AgendaCirugiaDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public AgendaCirugiaDetailDTO getAgenda(@PathVariable Long id) throws EntityNotFoundException {
        AgendaCirugiaEntity entity = agendaService.getAgenda(id);
        return modelMapper.map(entity, AgendaCirugiaDetailDTO.class);
    }

    @PutMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public AgendaCirugiaDTO updateAgenda(@PathVariable Long id, @RequestBody AgendaCirugiaDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        AgendaCirugiaEntity entity = modelMapper.map(dto, AgendaCirugiaEntity.class);
        AgendaCirugiaEntity updated = agendaService.updateAgenda(id, entity);
        return modelMapper.map(updated, AgendaCirugiaDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deleteAgenda(@PathVariable Long id) throws EntityNotFoundException {
        agendaService.deleteAgenda(id);
    }
}


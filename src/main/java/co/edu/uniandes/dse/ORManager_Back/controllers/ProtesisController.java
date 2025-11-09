package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.*;
import co.edu.uniandes.dse.ORManager_Back.entities.ProtesisEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.ProtesisService;


@RestController
@RequestMapping("/protesis")
public class ProtesisController {


    @Autowired private ProtesisService service;
    @Autowired private ModelMapper modelMapper;


    // Busca y lista todas las protesis
    @ResponseStatus(HttpStatus.OK)
    @GetMapping
    public List<ProtesisDTO> list(){
        return service.getProtesis().stream()
                .map(e -> modelMapper.map(e, ProtesisDTO.class)).toList();
    }

    // Busca una protesis por id
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/{id}")
    public ProtesisDetailDTO find(@PathVariable Long id) throws EntityNotFoundException {
        return modelMapper.map(service.getProtesis(id), ProtesisDetailDTO.class);
    }

    // Crea una nueva protesis
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProtesisDTO create(@RequestBody @Validated ProtesisDTO dto){
        ProtesisEntity e = modelMapper.map(dto, ProtesisEntity.class);
        return modelMapper.map(service.createProtesis(e), ProtesisDTO.class);
    }

    // Actualiza una protesis existente
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ProtesisDTO update(@PathVariable Long id,
                              @RequestBody @Validated ProtesisDTO dto)
            throws EntityNotFoundException {
        ProtesisEntity e = modelMapper.map(dto, ProtesisEntity.class);
        return modelMapper.map(service.updateProtesis(id, e), ProtesisDTO.class);
    }

    // Elimina una protesis por id
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        service.deleteProtesis(id);
    }
}
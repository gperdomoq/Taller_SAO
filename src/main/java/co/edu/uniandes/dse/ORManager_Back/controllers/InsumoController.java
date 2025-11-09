package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.*;
import co.edu.uniandes.dse.ORManager_Back.entities.InsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.InsumoService;

@RestController
@RequestMapping("/insumos")
public class InsumoController {

    @Autowired private InsumoService insumoService;
    @Autowired private ModelMapper modelMapper;


    // Busca y lista todos los insumos
    @ResponseStatus(HttpStatus.OK)
    @GetMapping
    public List<InsumoDTO> list() {
        return insumoService.getInsumos().stream()
            .map(e -> modelMapper.map(e, InsumoDTO.class)).collect(Collectors.toCollection(ArrayList::new));
    }

    // Busca un insumo por id
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/{id}")
    public InsumoDetailDTO find(@PathVariable Long id) throws EntityNotFoundException {
        return modelMapper.map(insumoService.getInsumo(id), InsumoDetailDTO.class);
    }

    // Crea un nuevo insumo
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InsumoDTO create(@Validated @RequestBody InsumoDTO dto) {
        InsumoEntity entity = modelMapper.map(dto, InsumoEntity.class);
        return modelMapper.map(insumoService.createInsumo(entity), InsumoDTO.class);
    }

    // Actualiza un insumo existente
    @ResponseStatus(HttpStatus.OK)
    @PutMapping("/{id}")
    public InsumoDTO update(@PathVariable Long id, @Validated @RequestBody InsumoDTO dto)
            throws EntityNotFoundException {
        InsumoEntity entity = modelMapper.map(dto, InsumoEntity.class);
        return modelMapper.map(insumoService.updateInsumo(id, entity), InsumoDTO.class);
    }

    // Elimina un insumo por id
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        insumoService.deleteInsumo(id);
    }
}
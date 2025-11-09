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
import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.InventarioService;


@RestController
@RequestMapping("/inventarios")
public class InventarioController {

    @Autowired private InventarioService inventarioService;
    @Autowired private ModelMapper modelMapper;


    // Busca y lista todos los inventarios
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<InventarioDTO> list() {
        return inventarioService.getInventarios().stream()
           .map(e -> modelMapper.map(e, InventarioDTO.class))
           .collect(Collectors.toCollection(ArrayList::new));
    }

    // Busca un inventario por id
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public InventarioDetailDTO find(@PathVariable Long id) throws EntityNotFoundException {
        InventarioEntity e = inventarioService.getInventario(id);
        return modelMapper.map(e, InventarioDetailDTO.class);
    }

    // Crea un nuevo inventario
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventarioDTO create(@Validated @RequestBody InventarioDTO dto) {
        InventarioEntity entity = modelMapper.map(dto, InventarioEntity.class);
        return modelMapper.map(inventarioService.createInventario(entity), InventarioDTO.class);
    }

    // Actualiza un inventario existente
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public InventarioDTO update(@PathVariable Long id, @Validated @RequestBody InventarioDTO dto)
            throws EntityNotFoundException {
        InventarioEntity entity = modelMapper.map(dto, InventarioEntity.class);
        return modelMapper.map(inventarioService.updateInventario(id, entity), InventarioDTO.class);
    }

    // Elimina un inventario por id
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        inventarioService.deleteInventario(id);
    }

    // Devuelve la cantidad de insumos disponibles en el inventario
    @GetMapping("/cantidad-disponible")
    @ResponseStatus(HttpStatus.OK)
    public int helperCantidadDisponible() { return inventarioService.getCantidadDisponible(); }
}
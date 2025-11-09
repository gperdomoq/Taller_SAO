package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.ArrayList;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.InsumoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.InsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.InventarioInsumoService;
import co.edu.uniandes.dse.ORManager_Back.services.InsumoService;


@RestController
@RequestMapping("/inventarios")
public class InventarioInsumoController {


    @Autowired private InventarioInsumoService service;
    @Autowired private InsumoService insumoService;
    @Autowired private ModelMapper modelMapper;


    // Asocia un insumo existente a un inventario
    @PostMapping("/{inventarioId}/insumos/{insumoId}")
    @ResponseStatus(HttpStatus.OK)
    public InsumoDTO add(@PathVariable Long inventarioId, @PathVariable Long insumoId)
            throws EntityNotFoundException {
        var e = service.addInsumo(inventarioId, insumoId);
        return modelMapper.map(e, InsumoDTO.class);
    }

    // Busca y lista todos los insumos asociados a un inventario
    @GetMapping("/{inventarioId}/insumos")
    @ResponseStatus(HttpStatus.OK)
    public List<InsumoDTO> list(@PathVariable Long inventarioId)
            throws EntityNotFoundException {
        return service.getInsumos(inventarioId).stream()
                .map(i -> modelMapper.map(i, InsumoDTO.class)).toList();
    }

    // Busca un insumo asociado a un inventario por su ID
    @GetMapping("/{inventarioId}/insumos/{insumoId}")
    @ResponseStatus(HttpStatus.OK)
    public InsumoDTO get(@PathVariable Long inventarioId, @PathVariable Long insumoId)
            throws EntityNotFoundException {
        var entity = service.getInsumos(inventarioId).stream()
                .filter(i -> i.getId().equals(insumoId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("El insumo con id " + insumoId +
                        " no está asociado al inventario " + inventarioId));
        return modelMapper.map(entity, InsumoDTO.class);
    }

    // Reemplaza los insumos asociados a un inventario
    @PutMapping("/{inventarioId}/insumos")
    @ResponseStatus(HttpStatus.OK)
    public List<InsumoDTO> replace(@PathVariable Long inventarioId, @RequestBody List<Long> insumoIds)throws EntityNotFoundException {
        List<InsumoEntity> insumos = new ArrayList<>();
        for (Long id : insumoIds) {
            insumos.add(insumoService.getInsumo(id));
        }
        return service.replaceInsumos(inventarioId, insumos).stream()
                .map(i -> modelMapper.map(i, InsumoDTO.class))
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    // Desasocia un insumo de un inventario
    @DeleteMapping("/{inventarioId}/insumos/{insumoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long inventarioId, @PathVariable Long insumoId)
            throws EntityNotFoundException {
        service.removeInsumo(inventarioId, insumoId);
    }
}
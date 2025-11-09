package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.InventarioDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.InsumoInventarioService;
import co.edu.uniandes.dse.ORManager_Back.services.InventarioService;
import co.edu.uniandes.dse.ORManager_Back.services.InsumoService;
import co.edu.uniandes.dse.ORManager_Back.services.InventarioInsumoService;


@RestController
@RequestMapping("/insumos/{insumoId}/inventarios")
public class InsumoInventarioController {

 
    @Autowired private InsumoInventarioService service;
    @Autowired private InventarioService inventarioService;
    @Autowired private InventarioInsumoService inventarioInsumoService;
    @Autowired private InsumoService insumoService;
    @Autowired private ModelMapper modelMapper;


    // Obtiene el inventario asociado a un insumo
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public InventarioDTO getInventario(@PathVariable Long insumoId) throws EntityNotFoundException {
        InventarioEntity inv = service.getInventario(insumoId);
        return modelMapper.map(inv, InventarioDTO.class);
    }

    // Asocia un inventario existente a un insumo
    @PutMapping("/{inventarioId}")
    @ResponseStatus(HttpStatus.OK)
    public InventarioDTO replaceInventario(@PathVariable Long insumoId, @PathVariable Long inventarioId)
      throws EntityNotFoundException {
        var insumo = insumoService.getInsumo(insumoId);
        var actual = insumo.getInventario();
        if (actual != null && !actual.getId().equals(inventarioId)) {
        inventarioInsumoService.removeInsumo(actual.getId(), insumoId);
        }
        inventarioInsumoService.addInsumo(inventarioId, insumoId);
        var inv = inventarioService.getInventario(inventarioId);
        return modelMapper.map(inv, InventarioDTO.class);
    }

    // Desasocia el inventario de un insumo
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeInventario(@PathVariable Long insumoId) throws EntityNotFoundException {
        service.removeInventario(insumoId);
    }
}
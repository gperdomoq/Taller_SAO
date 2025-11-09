package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.InventarioDTO;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.SolicitudInsumoInventarioService;
import co.edu.uniandes.dse.ORManager_Back.services.InventarioSolicitudInsumoService;
import co.edu.uniandes.dse.ORManager_Back.services.SolicitudInsumoService;
import co.edu.uniandes.dse.ORManager_Back.services.InventarioService;


@RestController
@RequestMapping("/solicitudes-insumo")
public class SolicitudInsumoInventarioController {


    @Autowired private SolicitudInsumoInventarioService service;
    @Autowired private SolicitudInsumoService solicitudInsumoService;
    @Autowired private InventarioSolicitudInsumoService inventarioSolicitudService;
    @Autowired private InventarioService inventarioService;
    @Autowired private ModelMapper modelMapper;


    // Obtiene el inventario asociado a una solicitud insumo
    @GetMapping("/{solicitudId}/inventario")
    @ResponseStatus(HttpStatus.OK)
    public InventarioDTO getInventario(@PathVariable Long solicitudId) throws EntityNotFoundException {
        return modelMapper.map(service.getInventario(solicitudId), InventarioDTO.class);
    }

    // Asocia un inventario existente a una solicitud insumo
    @PutMapping("/{solicitudId}/inventario/{inventarioId}")
    @ResponseStatus(HttpStatus.OK)
    public InventarioDTO replaceInventario(@PathVariable Long solicitudId, @PathVariable Long inventarioId)
      throws EntityNotFoundException {
    var solicitud = solicitudInsumoService.getSolicitudInsumo(solicitudId)
        .orElseThrow(() -> new EntityNotFoundException("No existe la solicitud " + solicitudId));
    var actual = solicitud.getInventario();
    if (actual != null && !actual.getId().equals(inventarioId)) {
      inventarioSolicitudService.removeSolicitud(actual.getId(), solicitudId);
    }
    inventarioSolicitudService.addSolicitud(inventarioId, solicitudId);
    var inv = inventarioService.getInventario(inventarioId);
    return modelMapper.map(inv, InventarioDTO.class);
    }

    // Desasocia el inventario de una solicitud insumo
    @DeleteMapping("/{solicitudId}/inventario")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeInventario(@PathVariable Long solicitudId) throws EntityNotFoundException {
        service.removeInventario(solicitudId);
    }
}
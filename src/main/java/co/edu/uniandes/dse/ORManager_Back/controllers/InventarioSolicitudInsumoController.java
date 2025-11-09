package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.SolicitudInsumoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.InventarioSolicitudInsumoService;
import co.edu.uniandes.dse.ORManager_Back.services.SolicitudInsumoService;


@RestController
@RequestMapping("/inventarios/{inventarioId}/solicitudes")
public class InventarioSolicitudInsumoController {


    @Autowired private InventarioSolicitudInsumoService service;
    @Autowired private SolicitudInsumoService solicitudService;
    @Autowired private ModelMapper modelMapper;


    // Asocia una solicitud insumo existente a un inventario
    @PostMapping("/{solicitudId}")
    @ResponseStatus(HttpStatus.OK)
    public SolicitudInsumoDTO add(@PathVariable Long inventarioId, @PathVariable Long solicitudId)
            throws EntityNotFoundException {
        var e = service.addSolicitud(inventarioId, solicitudId);
        return modelMapper.map(e, SolicitudInsumoDTO.class);
    }

    // Busca y lista todas las solicitudes insumo asociadas a un inventario
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<SolicitudInsumoDTO> list(@PathVariable Long inventarioId)
            throws EntityNotFoundException {
        return service.getSolicitudes(inventarioId).stream()
                .map(s -> modelMapper.map(s, SolicitudInsumoDTO.class)).toList();
    }

    // Busca una solicitud insumo asociada a un inventario por su ID
    @GetMapping("/{solicitudId}")
    @ResponseStatus(HttpStatus.OK)
    public SolicitudInsumoDTO get(@PathVariable Long inventarioId, @PathVariable Long solicitudId)
      throws EntityNotFoundException {
    var entity = service.getSolicitudes(inventarioId).stream()
        .filter(s -> s.getId().equals(solicitudId))
        .findFirst()
        .orElseThrow(() -> new EntityNotFoundException(
            "La solicitud " + solicitudId + " no está asociada al inventario " + inventarioId));
    return modelMapper.map(entity, SolicitudInsumoDTO.class);
    }

    // Reemplaza las solicitudes insumo asociadas a un inventario
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public List<SolicitudInsumoDTO> replace(@PathVariable Long inventarioId,
                                          @RequestBody List<Long> solicitudIds)
      throws EntityNotFoundException {
    List<SolicitudInsumoEntity> solicitudes = new ArrayList<>();
    for (Long id : solicitudIds) {
      SolicitudInsumoEntity s = solicitudService.getSolicitudInsumo(id)
          .orElseThrow(() -> new EntityNotFoundException("No existe la solicitud " + id));
      solicitudes.add(s);
    }
    return service.replaceSolicitudes(inventarioId, solicitudes).stream()
        .map(s -> modelMapper.map(s, SolicitudInsumoDTO.class))
        .collect(Collectors.toCollection(ArrayList::new));
    }

    // Desasocia una solicitud insumo existente de un inventario
    @DeleteMapping("/{solicitudId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long inventarioId, @PathVariable Long solicitudId)
            throws EntityNotFoundException {
        service.removeSolicitud(inventarioId, solicitudId);
    }
}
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
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.CirugiaSolicitudInsumoService;
import co.edu.uniandes.dse.ORManager_Back.services.SolicitudInsumoService;


@RestController
@RequestMapping("/cirugias")
public class CirugiaSolicitudInsumoController {


    @Autowired private CirugiaSolicitudInsumoService service;
    @Autowired private SolicitudInsumoService solicitudService;
    @Autowired private ModelMapper modelMapper;


    // Asocia una solicitud insumo existente a una cirugia
    @PostMapping("/{cirugiaId}/solicitudes/{solicitudId}")
    @ResponseStatus(HttpStatus.OK)
    public SolicitudInsumoDTO add(@PathVariable Long cirugiaId, @PathVariable Long solicitudId)
            throws EntityNotFoundException, IllegalOperationException {
        return modelMapper.map(service.addSolicitudInsumo(cirugiaId, solicitudId), SolicitudInsumoDTO.class);
    }

    // Busca y lista todas las solicitudes insumo asociadas a una cirugia
    @GetMapping("/{cirugiaId}/solicitudes")
    @ResponseStatus(HttpStatus.OK)
    public List<SolicitudInsumoDTO> list(@PathVariable Long cirugiaId)
      throws EntityNotFoundException {
        return service.getSolicitudes(cirugiaId).stream()
        .map(s -> modelMapper.map(s, SolicitudInsumoDTO.class)).collect(Collectors.toCollection(ArrayList::new));
    }

    // Busca una solicitud insumo asociada a una cirugia por su ID
    @GetMapping("/{cirugiaId}/solicitudes/{solicitudId}")
    @ResponseStatus(HttpStatus.OK)
    public SolicitudInsumoDTO get(@PathVariable Long cirugiaId, @PathVariable Long solicitudId)
        throws EntityNotFoundException {
        var entity = service.getSolicitudes(cirugiaId).stream()
            .filter(s -> s.getId().equals(solicitudId))
            .findFirst()
            .orElseThrow(() -> new EntityNotFoundException(
                "La solicitud " + solicitudId + " no está asociada a la cirugía " + cirugiaId));
        return modelMapper.map(entity, SolicitudInsumoDTO.class);
    }

    // Reemplaza las solicitudes insumo asociadas a una cirugia
    @PutMapping("/{cirugiaId}/solicitudes")
    @ResponseStatus(HttpStatus.OK)
    public List<SolicitudInsumoDTO> replace(@PathVariable Long cirugiaId,
                                            @RequestBody List<Long> solicitudIds)
        throws EntityNotFoundException {
        List<SolicitudInsumoEntity> solicitudes = new ArrayList<>();
        for (Long id : solicitudIds) {
        solicitudes.add(solicitudService.getSolicitudInsumo(id)
            .orElseThrow(() -> new EntityNotFoundException("No existe la solicitud " + id)));
        }
        return service.replaceSolicitudes(cirugiaId, solicitudes).stream()
            .map(s -> modelMapper.map(s, SolicitudInsumoDTO.class))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    // Desasocia una solicitud insumo existente de una cirugia
    @DeleteMapping("/{cirugiaId}/solicitudes/{solicitudId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long cirugiaId, @PathVariable Long solicitudId)
        throws EntityNotFoundException {
        service.removeSolicitud(cirugiaId, solicitudId);
        }
}
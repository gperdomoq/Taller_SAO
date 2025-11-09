package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.*;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.services.SolicitudInsumoService;


@RestController
@RequestMapping("/solicitudes-insumo")
public class SolicitudInsumoController {


    @Autowired private SolicitudInsumoService service;
    @Autowired private ModelMapper modelMapper;

    // Busca y lista todas las solicitudes insumo
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<SolicitudInsumoDTO> list(){
        return service.getSolicitudesInsumo().stream()
                .map(e -> modelMapper.map(e, SolicitudInsumoDTO.class)).toList();
    }

    // Busca una solicitud insumo por id
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public SolicitudInsumoDetailDTO find(@PathVariable Long id){
        return modelMapper.map(service.getSolicitudInsumo(id), SolicitudInsumoDetailDTO.class);
    }

    // Crea una nueva solicitud insumo
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudInsumoDTO create(@RequestBody @Validated SolicitudInsumoDTO dto){
        SolicitudInsumoEntity e = modelMapper.map(dto, SolicitudInsumoEntity.class);
        return modelMapper.map(service.createSolicitudInsumo(e), SolicitudInsumoDTO.class);
    }

    // Actualiza una solicitud insumo existente
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public SolicitudInsumoDTO update(@PathVariable Long id,
                                     @RequestBody @Validated SolicitudInsumoDTO dto){
        SolicitudInsumoEntity e = modelMapper.map(dto, SolicitudInsumoEntity.class);
        return modelMapper.map(service.updateSolicitudInsumo(id, e), SolicitudInsumoDTO.class);
    }

    // Elimina una solicitud insumo por id
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        service.eliminarSolicitud(id);
    }
}
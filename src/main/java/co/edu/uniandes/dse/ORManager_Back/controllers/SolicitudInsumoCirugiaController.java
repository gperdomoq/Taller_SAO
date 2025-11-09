package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.CirugiaService;
import co.edu.uniandes.dse.ORManager_Back.services.CirugiaSolicitudInsumoService;
import co.edu.uniandes.dse.ORManager_Back.services.SolicitudInsumoService;


@RestController
@RequestMapping("/solicitudes-insumo")
public class SolicitudInsumoCirugiaController {


    @Autowired private SolicitudInsumoService solicitudService;
    @Autowired private CirugiaService cirugiaService;
    @Autowired private CirugiaSolicitudInsumoService cirugiaSolicitudService;
    @Autowired private ModelMapper modelMapper;


    String sol = "No existe la solicitud ";

    // Obtiene la cirugia asociada a una solicitud insumo
    @GetMapping("/{solicitudId}/cirugias")
    @ResponseStatus(HttpStatus.OK)
    public CirugiaDTO getCirugia(@PathVariable Long solicitudId) throws EntityNotFoundException {
        var sol = solicitudService.getSolicitudInsumo(solicitudId)
            .orElseThrow(() -> new EntityNotFoundException(sol+ solicitudId));
        var c = sol.getCirugia();
        if (c == null) throw new EntityNotFoundException("La solicitud no tiene cirugía asociada");
        return modelMapper.map(c, CirugiaDTO.class);
    }

    // Asocia una cirugia existente a una solicitud insumo
    @PutMapping("/{solicitudId}/cirugias/{cirugiaId}")
    @ResponseStatus(HttpStatus.OK)
    public CirugiaDTO replaceCirugia(@PathVariable Long solicitudId, @PathVariable Long cirugiaId)
        throws EntityNotFoundException, IllegalOperationException {
        var sol = solicitudService.getSolicitudInsumo(solicitudId)
            .orElseThrow(() -> new EntityNotFoundException(sol + solicitudId));
        var actual = sol.getCirugia();
        if (actual != null && !actual.getId().equals(cirugiaId)) {
        cirugiaSolicitudService.removeSolicitud(actual.getId(), solicitudId);
        }
        cirugiaSolicitudService.addSolicitudInsumo(cirugiaId, solicitudId);
        return modelMapper.map(cirugiaService.getCirugia(cirugiaId), CirugiaDTO.class);
    }

    // Desasocia la cirugia de una solicitud insumo
    @DeleteMapping("/{solicitudId}/cirugias")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCirugia(@PathVariable Long solicitudId) throws EntityNotFoundException {
        var sol = solicitudService.getSolicitudInsumo(solicitudId)
            .orElseThrow(() -> new EntityNotFoundException(sol + solicitudId));
        var actual = sol.getCirugia();
        if (actual == null) return;
        cirugiaSolicitudService.removeSolicitud(actual.getId(), solicitudId);
    }
}
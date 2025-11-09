package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.modelmapper.ModelMapper;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;

import co.edu.uniandes.dse.ORManager_Back.services.AsignacionPersonalCirugiaService;
import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;

@RestController
@RequestMapping("/asignacionPersonales")
public class AsignacionPersonalCirugiaController {

    @Autowired
    private AsignacionPersonalCirugiaService asignacionService;

    @Autowired
    private ModelMapper modelMapper;


    @PostMapping(value = "/{asignacionPersonalId}/cirugia/{cirugiaId}")
    public CirugiaDTO addCirugia(@PathVariable Long asignacionPersonalId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        CirugiaEntity cirugiaEntity = asignacionService.addCirugia(asignacionPersonalId, cirugiaId);
        return modelMapper.map(cirugiaEntity, CirugiaDTO.class);
    }

    @PutMapping(value = "/{asignacionPersonalId}/cirugia/{cirugiaId}")
    public CirugiaDTO replaceCirugia(@PathVariable Long asignacionPersonalId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        CirugiaEntity cirugiaEntity = asignacionService.replaceCirugia(asignacionPersonalId, cirugiaId);
        return modelMapper.map(cirugiaEntity, CirugiaDTO.class);
    }

    @DeleteMapping(value = "/{asignacionPersonalId}/cirugia")
    public void removeCirugia(@PathVariable Long asignacionPersonalId) throws EntityNotFoundException {
        asignacionService.removeCirugia(asignacionPersonalId);
    }




}

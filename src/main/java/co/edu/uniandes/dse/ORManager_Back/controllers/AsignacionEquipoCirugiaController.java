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

import co.edu.uniandes.dse.ORManager_Back.services.AsignacionEquipoCirugiaService;
import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;

@RestController
@RequestMapping("/asignacionEquipos")
public class AsignacionEquipoCirugiaController {

    @Autowired
    private AsignacionEquipoCirugiaService asignacionService;

    @Autowired
    private ModelMapper modelMapper;


    @PostMapping(value = "/{asignacionEquipoId}/cirugia/{cirugiaId}")
    public CirugiaDTO addCirugia(@PathVariable Long asignacionEquipoId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        CirugiaEntity cirugiaEntity = asignacionService.addCirugia(asignacionEquipoId, cirugiaId);
        return modelMapper.map(cirugiaEntity, CirugiaDTO.class);
    }

    @PutMapping(value = "/{asignacionEquipoId}/cirugia/{cirugiaId}")
    public CirugiaDTO replaceCirugia(@PathVariable Long asignacionEquipoId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        CirugiaEntity cirugiaEntity = asignacionService.replaceCirugia(asignacionEquipoId, cirugiaId);
        return modelMapper.map(cirugiaEntity, CirugiaDTO.class);
    }

    @DeleteMapping(value = "/{asignacionEquipoId}/cirugia")
    public void removeCirugia(@PathVariable Long asignacionEquipoId) throws EntityNotFoundException {
        asignacionService.removeCirugia(asignacionEquipoId);
    }




}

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

import co.edu.uniandes.dse.ORManager_Back.services.HistoriaClinicaCirugiaService;
import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;

@RestController
@RequestMapping("/historiasClinicas")
public class HistoriaClinicaCirugiaController{

    @Autowired
    private HistoriaClinicaCirugiaService historiaClinicaService;

    @Autowired
    private ModelMapper modelMapper;


    @PostMapping(value = "/{historiaClinicaId}/cirugia/{cirugiaId}")
    public CirugiaDTO addCirugia(@PathVariable Long historiaClinicaId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        CirugiaEntity cirugiaEntity = historiaClinicaService.addCirugia(historiaClinicaId, cirugiaId);
        return modelMapper.map(cirugiaEntity, CirugiaDTO.class);
    }

    @PutMapping(value = "/{historiaClinicaId}/cirugia/{cirugiaId}")
    public CirugiaDTO replaceCirugia(@PathVariable Long historiaClinicaId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        CirugiaEntity cirugiaEntity = historiaClinicaService.replaceCirugia(historiaClinicaId, cirugiaId);
        return modelMapper.map(cirugiaEntity, CirugiaDTO.class);
    }

    @DeleteMapping(value = "/{historiaClinicaId}/cirugia")
    public void removeCirugia(@PathVariable Long historiaClinicaId) throws EntityNotFoundException {
        historiaClinicaService.removeCirugia(historiaClinicaId);
    }




}

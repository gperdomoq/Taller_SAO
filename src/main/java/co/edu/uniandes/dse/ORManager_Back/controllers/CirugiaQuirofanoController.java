package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import co.edu.uniandes.dse.ORManager_Back.dto.QuirofanoDTO;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.CirugiaQuirofanoService;
import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import org.modelmapper.ModelMapper;

@RestController
@RequestMapping("/cirugias")
public class CirugiaQuirofanoController {

    @Autowired
    private CirugiaQuirofanoService cirugiaQuirofanoService;

    @Autowired
    private ModelMapper modelMapper;
	
    @PostMapping(value = "/{cirugiaId}/quirofano/{quirofanoId}")
    public QuirofanoDTO addQuirofano(@PathVariable Long cirugiaId, @PathVariable Long quirofanoId) throws EntityNotFoundException {
        QuirofanoEntity quirofanoEntity = cirugiaQuirofanoService.addQuirofano(cirugiaId, quirofanoId);
        return modelMapper.map(quirofanoEntity, QuirofanoDTO.class);
    }
    @PutMapping(value = "/{cirugiaId}/quirofano/{quirofanoId}")
    public QuirofanoDTO replaceQuirofano(@PathVariable Long cirugiaId, @PathVariable Long quirofanoId) throws EntityNotFoundException {
        QuirofanoEntity quirofanoEntity = cirugiaQuirofanoService.replaceQuirofano(cirugiaId, quirofanoId);
        return modelMapper.map(quirofanoEntity, QuirofanoDTO.class);
    }

    @DeleteMapping(value = "/{cirugiaId}/quirofano")
    public void removeQuirofano(@PathVariable Long cirugiaId) throws EntityNotFoundException {
        cirugiaQuirofanoService.removeQuirofano(cirugiaId);
    
}
}

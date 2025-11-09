package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.AgendaCirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.AgendaCirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.AdministradorAgendaCirugiaService;

@RestController
@RequestMapping("/administradores/{adminId}/agenda")
public class AdministradorAgendaCirugiaController {

    @Autowired
    private AdministradorAgendaCirugiaService service;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/{agendaId}")
    public AgendaCirugiaDTO addAgendaToAdministrador(@PathVariable Long adminId, @PathVariable Long agendaId)
            throws EntityNotFoundException, IllegalOperationException {
        AgendaCirugiaEntity agenda = service.addAgendaToAdministrador(adminId, agendaId);
        return modelMapper.map(agenda, AgendaCirugiaDTO.class);
    }

    @GetMapping
    public AgendaCirugiaDTO getAgendaByAdministrador(@PathVariable Long adminId) throws EntityNotFoundException {
        AgendaCirugiaEntity agenda = service.getAgendaByAdministrador(adminId);
        return modelMapper.map(agenda, AgendaCirugiaDTO.class);
    }

    @PutMapping("/{agendaId}")
    public AgendaCirugiaDTO replaceAgenda(@PathVariable Long adminId, @PathVariable Long agendaId)
            throws EntityNotFoundException {
        AgendaCirugiaEntity agenda = service.replaceAgenda(adminId, agendaId);
        return modelMapper.map(agenda, AgendaCirugiaDTO.class);
    }

    @DeleteMapping
    public void removeAgendaFromAdministrador(@PathVariable Long adminId) throws EntityNotFoundException {
        service.removeAgendaFromAdministrador(adminId);
    }
}

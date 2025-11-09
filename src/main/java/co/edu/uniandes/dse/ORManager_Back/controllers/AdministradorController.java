package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.AdministradorDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.AdministradorDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.AdministradorEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.AdministradorService;

@RestController
@RequestMapping(value = "/administradores")
public class AdministradorController {

    @Autowired
    private AdministradorService adminService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdministradorDTO createAdministrador(@RequestBody AdministradorDTO dto) throws IllegalOperationException {
        AdministradorEntity entity = modelMapper.map(dto, AdministradorEntity.class);
        AdministradorEntity saved = adminService.createAdministrador(entity);
        return modelMapper.map(saved, AdministradorDTO.class);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<AdministradorDTO> getAdministradores() {
        return adminService.getAdministradores()
                .stream()
                .map(e -> modelMapper.map(e, AdministradorDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AdministradorDetailDTO getAdministrador(@PathVariable Long id) throws EntityNotFoundException {
        AdministradorEntity entity = adminService.getAdministrador(id);
        return modelMapper.map(entity, AdministradorDetailDTO.class);
    }

    @PutMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AdministradorDTO updateAdministrador(@PathVariable Long id, @RequestBody AdministradorDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        AdministradorEntity entity = modelMapper.map(dto, AdministradorEntity.class);
        AdministradorEntity updated = adminService.updateAdministrador(id, entity);
        return modelMapper.map(updated, AdministradorDTO.class);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAdministrador(@PathVariable Long id) throws EntityNotFoundException {
        adminService.deleteAdministrador(id);
    }
}

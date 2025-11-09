package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.UsuarioSistemaDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.UsuarioSistemaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.UsuarioSistemaService;

@RestController
@RequestMapping("/usuarios")
public class UsuarioSistemaController {

    @Autowired
    private UsuarioSistemaService usuarioSistemaService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public UsuarioSistemaDTO createUsuarioSistema(@RequestBody UsuarioSistemaDTO usuarioSistemaDTO) throws IllegalOperationException {
        UsuarioSistemaEntity usuarioSistema = modelMapper.map(usuarioSistemaDTO, UsuarioSistemaEntity.class);
        UsuarioSistemaEntity createdUsuarioSistema = usuarioSistemaService.createUsuarioSistema(usuarioSistema);
        return modelMapper.map(createdUsuarioSistema, UsuarioSistemaDTO.class);
    }

    @GetMapping
    public ResponseEntity<List<UsuarioSistemaDTO>> getUsuariosSistema() {
        List<UsuarioSistemaEntity> usuariosSistema = usuarioSistemaService.getUsuariosSistema();
        List<UsuarioSistemaDTO> usuariosSistemaDTO = usuariosSistema.stream().map(u -> modelMapper.map(u, UsuarioSistemaDTO.class)).toList();
        return ResponseEntity.ok(usuariosSistemaDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioSistemaDTO> getUsuarioSistemaById(@PathVariable Long id) throws EntityNotFoundException {
        UsuarioSistemaEntity usuarioSistema = usuarioSistemaService.getUsuarioSistema(id);
        UsuarioSistemaDTO usuarioSistemaDTO = modelMapper.map(usuarioSistema, UsuarioSistemaDTO.class);
        return ResponseEntity.ok(usuarioSistemaDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioSistemaDTO> updateUsuarioSistema(@PathVariable Long id, @Valid @RequestBody UsuarioSistemaDTO usuarioSistemaDTO) throws EntityNotFoundException, IllegalOperationException {
        UsuarioSistemaEntity usuarioSistema = modelMapper.map(usuarioSistemaDTO, UsuarioSistemaEntity.class);
        UsuarioSistemaEntity updatedUsuarioSistema = usuarioSistemaService.updateUsuarioSistema(id, usuarioSistema);
        UsuarioSistemaDTO response = modelMapper.map(updatedUsuarioSistema, UsuarioSistemaDTO.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUsuarioSistema(@PathVariable Long id) throws EntityNotFoundException {
        usuarioSistemaService.deleteUsuarioSistema(id);
        return ResponseEntity.noContent().build();
    }
}

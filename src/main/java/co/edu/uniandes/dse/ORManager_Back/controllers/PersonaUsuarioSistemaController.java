package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.UsuarioSistemaDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.UsuarioSistemaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.PersonaUsuarioSistemaService;

@RestController
@RequestMapping("/personas/{personaId}/usuariosSistema")
public class PersonaUsuarioSistemaController {

    @Autowired
    private PersonaUsuarioSistemaService personaUsuarioSistemaService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping
    public ResponseEntity<List<UsuarioSistemaDTO>> getUsuariosSistemaByPersona(@PathVariable Long personaId) throws EntityNotFoundException {
        List<UsuarioSistemaEntity> usuariosSistema = personaUsuarioSistemaService.getUsuariosSistemaByPersona(personaId);
        List<UsuarioSistemaDTO> dtos = usuariosSistema.stream().map(u -> modelMapper.map(u, UsuarioSistemaDTO.class)).toList();
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/{usuarioSistemaId}")
    public ResponseEntity<UsuarioSistemaDTO> addUsuarioSistemaToPersona(@PathVariable Long personaId, @PathVariable Long usuarioSistemaId) throws EntityNotFoundException {
        UsuarioSistemaEntity usuarioSistema = personaUsuarioSistemaService.addUsuarioSistemaToPersona(personaId, usuarioSistemaId);
        UsuarioSistemaDTO dto = modelMapper.map(usuarioSistema, UsuarioSistemaDTO.class);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{usuarioSistemaId}")
    public ResponseEntity<UsuarioSistemaDTO> getUsuarioSistemaOfPersona(@PathVariable Long personaId, @PathVariable Long usuarioSistemaId) throws EntityNotFoundException {
        UsuarioSistemaEntity usuarioSistema = personaUsuarioSistemaService.getUsuarioSistemaofPersona(personaId, usuarioSistemaId);
        UsuarioSistemaDTO dto = modelMapper.map(usuarioSistema, UsuarioSistemaDTO.class);
        return ResponseEntity.ok(dto);
    }

    @DeleteMapping("/{usuarioSistemaId}")
    public ResponseEntity<Void> removeUsuarioSistemaFromPersona(@PathVariable Long personaId, @PathVariable Long usuarioSistemaId) throws EntityNotFoundException {
        personaUsuarioSistemaService.removeUsuarioSistemaFromPersona(personaId, usuarioSistemaId);
        return ResponseEntity.noContent().build();
    }
}

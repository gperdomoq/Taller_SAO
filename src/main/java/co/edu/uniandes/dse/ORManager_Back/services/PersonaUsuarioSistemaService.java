package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.UsuarioSistemaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.PersonaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.UsuarioSistemaRepository;
import jakarta.transaction.Transactional;

@Service
public class PersonaUsuarioSistemaService {

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private UsuarioSistemaRepository usuarioSistemaRepository;

    @Transactional
    public List<UsuarioSistemaEntity> getUsuariosSistemaByPersona(Long personaId) throws EntityNotFoundException {
        PersonaEntity persona = personaRepository.findById(personaId)
                .orElseThrow(() -> new EntityNotFoundException("Persona no encontrada"));
        return persona.getUsuariosSistema();
    }

    @Transactional
    public UsuarioSistemaEntity addUsuarioSistemaToPersona(Long personaId, Long usuarioSistemaId)
            throws EntityNotFoundException {
        PersonaEntity persona = personaRepository.findById(personaId)
                .orElseThrow(() -> new EntityNotFoundException("Persona no encontrada"));
        UsuarioSistemaEntity usuarioSistema = usuarioSistemaRepository.findById(usuarioSistemaId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario del sistema no encontrado"));

        usuarioSistema.setPersona(persona);
        return usuarioSistemaRepository.save(usuarioSistema);
        }
    
        
@Transactional
public UsuarioSistemaEntity getUsuarioSistemaofPersona(Long personaId, Long usuarioSistemaId)
        throws EntityNotFoundException {

    PersonaEntity persona = personaRepository.findById(personaId)
            .orElseThrow(() -> new EntityNotFoundException("Persona no encontrada"));

    UsuarioSistemaEntity usuarioSistema = usuarioSistemaRepository.findById(usuarioSistemaId)
            .orElseThrow(() -> new EntityNotFoundException("Usuario del sistema no encontrado"));

    if (!persona.getUsuariosSistema().contains(usuarioSistema)) {
        throw new EntityNotFoundException("El usuario del sistema no está asociado a la persona");
    }

    return usuarioSistema;
}

    @Transactional
    public void removeUsuarioSistemaFromPersona(Long personaId, Long usuarioSistemaId) throws EntityNotFoundException {
        PersonaEntity persona = personaRepository.findById(personaId)
                .orElseThrow(() -> new EntityNotFoundException("Persona no encontrada"));
        UsuarioSistemaEntity usuarioSistema = usuarioSistemaRepository.findById(usuarioSistemaId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario del sistema no encontrado"));

        if (!persona.getUsuariosSistema().contains(usuarioSistema)) {
        throw new EntityNotFoundException("El usuario del sistema no está asociado a la persona");
    }
        usuarioSistema.setPersona(null);
        usuarioSistemaRepository.save(usuarioSistema);
} 
}

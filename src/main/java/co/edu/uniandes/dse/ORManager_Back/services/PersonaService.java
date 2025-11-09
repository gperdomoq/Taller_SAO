package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.PersonaRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PersonaService {

    @Autowired
    private PersonaRepository personaRepository;

    @Transactional
    public PersonaEntity createPersona(PersonaEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de persona");
        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre de la persona no puede estar vacío");
        if (entity.getContacto() == null || entity.getContacto().isEmpty())
            throw new IllegalOperationException("El contacto de la persona no puede estar vacío");

        return personaRepository.save(entity);
    }

    @Transactional
    public List<PersonaEntity> getPersonas() {
        log.info("Inicia proceso de consulta de todas las personas");
        return personaRepository.findAll();
    }

    @Transactional
    public PersonaEntity getPersona(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consulta de persona con id = {0}", id);
        Optional<PersonaEntity> persona = personaRepository.findById(id);
        if (persona.isEmpty())
            throw new EntityNotFoundException("Persona no encontrada");
        return persona.get();
    }

    @Transactional
    public PersonaEntity updatePersona(Long id, PersonaEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualización de persona con id = {0}", id);
        Optional<PersonaEntity> persona = personaRepository.findById(id);
        if (persona.isEmpty())
            throw new EntityNotFoundException("Persona no encontrada");

        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre de la persona no puede estar vacío");
        if (entity.getContacto() == null || entity.getContacto().isEmpty())
            throw new IllegalOperationException("El contacto de la persona no puede estar vacío");

        entity.setId(id);
        return personaRepository.save(entity);
    }

    @Transactional
    public void deletePersona(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrado de persona con id = {0}", id);
        if (!personaRepository.existsById(id))
            throw new EntityNotFoundException("Persona no encontrada");
        personaRepository.deleteById(id);
    }
}
package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonalApoyoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.PersonalApoyoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PersonalApoyoService {

    @Autowired
    private PersonalApoyoRepository personalApoyoRepository;

    @Transactional
    public List<PersonalApoyoEntity> getAll() {
        return personalApoyoRepository.findAll();
    }

    @Transactional
    public PersonalApoyoEntity getById(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el Personal de Apoyo con id = {}", id);
        Optional<PersonalApoyoEntity> personalApoyo = personalApoyoRepository.findById(id);
        if (personalApoyo.isEmpty())
            throw new EntityNotFoundException("Personal de Apoyo no encontrado con id " + id);
        return personalApoyo.get();
    }

    @Transactional
    public PersonalApoyoEntity create(PersonalApoyoEntity entity) throws IllegalOperationException {
        if (entity.getNombre() == null || entity.getNombre().isEmpty()) {
            throw new IllegalOperationException("El nombre es obligatorio.");
        }

        if (entity.getContacto() == null || entity.getContacto().isEmpty()) {
            throw new IllegalOperationException("El contacto es obligatorio.");
        }

        Optional<PersonalApoyoEntity> existente = personalApoyoRepository
            .findByNombreAndContacto(entity.getNombre(), entity.getContacto());

        if (existente.isPresent()) {
            throw new IllegalOperationException(
                "Ya existe un personal de apoyo con el mismo nombre y contacto."
            );
        }

        return personalApoyoRepository.save(entity);
    }


    @Transactional
    public PersonalApoyoEntity update(Long id, PersonalApoyoEntity updated) throws EntityNotFoundException {
        PersonalApoyoEntity existente = getById(id);

        existente.setNombre(updated.getNombre());
        existente.setContacto(updated.getContacto());

        return personalApoyoRepository.save(existente);
    }

    @Transactional
    public void delete(Long id) throws EntityNotFoundException {
        PersonalApoyoEntity entity = getById(id);
        personalApoyoRepository.delete(entity);
    }

}


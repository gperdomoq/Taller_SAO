package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonalMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.PersonalMedicoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PersonalMedicoService {

    @Autowired
    private PersonalMedicoRepository personalMedicoRepository;

    /**
     * Crear un nuevo personal médico
     */
    @Transactional
    public PersonalMedicoEntity createPersonalMedico(PersonalMedicoEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de personal médico");
        if (entity == null)
            throw new IllegalOperationException("El personal médico no puede ser null");
        if (entity.getNombre() == null || entity.getNombre().isBlank())
            throw new IllegalOperationException("El nombre del personal médico no puede estar vacío");
        return personalMedicoRepository.save(entity);
    }

    /**
     * Obtener todo el personal médico
     */
    @Transactional
    public List<PersonalMedicoEntity> getPersonalMedico() {
        log.info("Inicia proceso de consultar todo el personal médico");
        return personalMedicoRepository.findAll();
    }

    /**
     * Buscar un personal médico por id
     */
    @Transactional
    public PersonalMedicoEntity getPersonalMedico(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar personal médico con id = {}", id);
        return personalMedicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El personal médico no existe"));
    }

    /**
     * Actualizar un personal médico
     */
    @Transactional
    public PersonalMedicoEntity updatePersonalMedico(Long id, PersonalMedicoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar personal médico con id = {}", id);
        PersonalMedicoEntity existingEntity = personalMedicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El personal médico no existe"));

        if (entity.getNombre() == null || entity.getNombre().isBlank())
            throw new IllegalOperationException("El nombre del personal médico no puede estar vacío");

        existingEntity.setNombre(entity.getNombre());
        existingEntity.setEspecialidad(entity.getEspecialidad()); // Ajusta según los campos de la entidad
        return personalMedicoRepository.save(existingEntity);
    }

    /**
     * Eliminar un personal médico por id
     */
    @Transactional
    public void deletePersonalMedico(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar personal médico con id = {}", id);
        if (!personalMedicoRepository.existsById(id))
            throw new EntityNotFoundException("El personal médico no existe");

        personalMedicoRepository.deleteById(id);
    }
}

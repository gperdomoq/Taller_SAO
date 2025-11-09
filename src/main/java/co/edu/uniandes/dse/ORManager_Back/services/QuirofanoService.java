package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.QuirofanoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class QuirofanoService {

    @Autowired
    private QuirofanoRepository quirofanoRepository;

    private static final String NO_QUIROFANO = "Quirófano no encontrado";

    /**
     * Crear un nuevo quirofano
     */
    @Transactional
    public QuirofanoEntity createQuirofano(QuirofanoEntity quirofanoEntity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de un quirofano");

        if (quirofanoEntity.getNombre() == null || quirofanoEntity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre del quirófano es obligatorio.");

        if (!quirofanoEntity.getNombre().matches("^Qx-\\d{2}$"))
            throw new IllegalOperationException("El nombre del quirófano debe tener el formato 'Qx-##'. Ejemplo: Qx-01");

        Optional<QuirofanoEntity> existente = quirofanoRepository.findByNombre(quirofanoEntity.getNombre());
        if (existente.isPresent())
            throw new IllegalOperationException("Ya existe un quirófano con el nombre " + quirofanoEntity.getNombre());
    
        log.info("Termina proceso de creación de un quirofano");
        return quirofanoRepository.save(quirofanoEntity);
    }

    /**
     * Obtener todos los quirofanos
     */
    @Transactional
    public List<QuirofanoEntity> getQuirofanos() {
        log.info("Inicia proceso de consultar todos los quirofanos");
        return quirofanoRepository.findAll();
    }

    /**
     * Buscar un quirofano por ID
     */
    @Transactional
    public QuirofanoEntity getQuirofano(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el quirofano con id = {0}", id);
        Optional<QuirofanoEntity> quirofano = quirofanoRepository.findById(id);
        if (quirofano.isEmpty())
            throw new EntityNotFoundException(NO_QUIROFANO);
        return quirofano.get();
    }

    /**
     * Actualizar un quirofano
     */
    @Transactional
    public QuirofanoEntity updateQuirofano(Long id, QuirofanoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el quirofano con id = {}", id);

        Optional<QuirofanoEntity> quirofano = quirofanoRepository.findById(id);
        if (quirofano.isEmpty())
            throw new EntityNotFoundException(NO_QUIROFANO);

        entity.setNombre(quirofano.get().getNombre());
        entity.setId(id);
        log.info("Termina proceso de actualizar el quirofano con id = {0}", id);
        return quirofanoRepository.save(entity);
    }

    /**
     * Eliminar un quirofano
     */
    @Transactional
    public void deleteQuirofano(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar el quirofano con id = {0}", id);
        Optional<QuirofanoEntity> quirofano = quirofanoRepository.findById(id);
        if (quirofano.isEmpty())
            throw new EntityNotFoundException(NO_QUIROFANO);

        quirofanoRepository.deleteById(id);
        log.info("Termina proceso de borrar el quirofano con id = {0}", id);
    }

}

package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.EnfermeraRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EnfermeraService {

    @Autowired
    private EnfermeraRepository enfermeraRepository;

    /**
     * Crear una nueva enfermera
     */
    @Transactional
    public EnfermeraEntity createEnfermera(EnfermeraEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de enfermera");
        if (entity.getNombre() == null || entity.getNombre().isBlank())
            throw new IllegalOperationException("El nombre de la enfermera no puede estar vacío");
        return enfermeraRepository.save(entity);
    }

    /**
     * Obtener todas las enfermeras
     */
    @Transactional
    public List<EnfermeraEntity> getEnfermeras() {
        log.info("Inicia proceso de consultar todas las enfermeras");
        return enfermeraRepository.findAll();
    }

    /**
     * Buscar una enfermera por id
     */
    @Transactional
    public EnfermeraEntity getEnfermera(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar enfermera con id = {}", id);
        return enfermeraRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La enfermera no existe"));
    }

    /**
     * Actualizar una enfermera
     */
    @Transactional
    public EnfermeraEntity updateEnfermera(Long id, EnfermeraEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar enfermera con id = {}", id);
        enfermeraRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La enfermera no existe"));

        if (entity.getNombre() == null || entity.getNombre().isBlank())
            throw new IllegalOperationException("El nombre de la enfermera no puede estar vacío");

        entity.setId(id);
        return enfermeraRepository.save(entity);
    }

    /**
     * Eliminar una enfermera por id
     */
    @Transactional
    public void deleteEnfermera(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar enfermera con id = {}", id);
        if (!enfermeraRepository.existsById(id))
            throw new EntityNotFoundException("La enfermera no existe");

        enfermeraRepository.deleteById(id);
    }
}

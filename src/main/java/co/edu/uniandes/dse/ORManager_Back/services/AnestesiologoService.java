package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.AnestesiologoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AnestesiologoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AnestesiologoService {

    @Autowired
    private AnestesiologoRepository anestesiologoRepository;

    /**
     * Crear un nuevo anestesiólogo
     */
    @Transactional
    public AnestesiologoEntity createAnestesiologo(AnestesiologoEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de anestesiólogo");
        if (entity.getNombre() == null || entity.getNombre().isBlank())
            throw new IllegalOperationException("El nombre del anestesiólogo no puede estar vacío");
        return anestesiologoRepository.save(entity);
    }

    /**
     * Obtener todos los anestesiólogos
     */
    @Transactional
    public List<AnestesiologoEntity> getAnestesiologos() {
        log.info("Inicia proceso de consultar todos los anestesiólogos");
        return anestesiologoRepository.findAll();
    }

    /**
     * Buscar un anestesiólogo por id
     */
    @Transactional
    public AnestesiologoEntity getAnestesiologo(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar anestesiólogo con id = {}", id);
        return anestesiologoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El anestesiólogo no existe"));
    }

    /**
     * Actualizar un anestesiólogo
     */
    @Transactional
    public AnestesiologoEntity updateAnestesiologo(Long id, AnestesiologoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar anestesiólogo con id = {}", id);
        anestesiologoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El anestesiólogo no existe"));

        if (entity.getNombre() == null || entity.getNombre().isBlank())
            throw new IllegalOperationException("El nombre del anestesiólogo no puede estar vacío");

        entity.setId(id);
        return anestesiologoRepository.save(entity);
    }

    /**
     * Eliminar un anestesiólogo por id
     */
    @Transactional
    public void deleteAnestesiologo(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar anestesiólogo con id = {}", id);
        if (!anestesiologoRepository.existsById(id))
            throw new EntityNotFoundException("El anestesiólogo no existe");

        anestesiologoRepository.deleteById(id);
    }
}

package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.DirectivoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.DirectivoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DirectivoService {

    @Autowired
    private DirectivoRepository directivoRepository;

    
    @Transactional
    public DirectivoEntity createDirectivo(DirectivoEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de un directivo");
        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre del directivo no puede estar vacío");
        if (entity.getContacto() == null || entity.getContacto().isEmpty())
            throw new IllegalOperationException("El contacto del directivo no puede estar vacío");

        log.info("Termina proceso de creación de un directivo");
        return directivoRepository.save(entity);
    }

    /** Obtener todos los Directivos */
    @Transactional
    public List<DirectivoEntity> getDirectivos() {
        log.info("Inicia proceso de consultar todos los directivos");
        return directivoRepository.findAll();
    }

    /** Buscar un Directivo por ID */
    @Transactional
    public DirectivoEntity getDirectivo(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el directivo con id = {0}", id);
        Optional<DirectivoEntity> directivo = directivoRepository.findById(id);
        if (directivo.isEmpty())
            throw new EntityNotFoundException("Directivo no encontrado");
        return directivo.get();
    }

    /** Actualizar un Directivo */
    @Transactional
    public DirectivoEntity updateDirectivo(Long id, DirectivoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el directivo con id = {0}", id);
        Optional<DirectivoEntity> current = directivoRepository.findById(id);
        if (current.isEmpty())
            throw new EntityNotFoundException("Directivo no encontrado");

        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre del directivo no puede estar vacío");
        if (entity.getContacto() == null || entity.getContacto().isEmpty())
            throw new IllegalOperationException("El contacto del directivo no puede estar vacío");

        entity.setId(id);
        log.info("Termina proceso de actualizar el directivo con id = {0}", id);
        return directivoRepository.save(entity);
    }

    /** Eliminar un Directivo */
    @Transactional
    public void deleteDirectivo(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar el directivo con id = {0}", id);
        if (!directivoRepository.existsById(id))
            throw new EntityNotFoundException("Directivo no encontrado");

        directivoRepository.deleteById(id);
        log.info("Termina proceso de borrar el directivo con id = {0}", id);
    }
}
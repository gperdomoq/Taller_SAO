package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.CirujanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirujanoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CirujanoService {

    @Autowired
    private CirujanoRepository cirujanoRepository;

    /**
     * Crear un nuevo cirujano
     */
    @Transactional
    public CirujanoEntity createCirujano(CirujanoEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de cirujano");
        if (entity.getNombre() == null || entity.getNombre().isBlank())
            throw new IllegalOperationException("El nombre del cirujano no puede estar vacío");
        return cirujanoRepository.save(entity);
    }

    /**
     * Obtener todos los cirujanos
     */
    @Transactional
    public List<CirujanoEntity> getCirujanos() {
        log.info("Inicia proceso de consultar todos los cirujanos");
        return cirujanoRepository.findAll();
    }

    /**
     * Buscar un cirujano por id
     */
    @Transactional
    public CirujanoEntity getCirujano(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar cirujano con id = {}", id);
        return cirujanoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El cirujano no existe"));
    }

    /**
     * Actualizar un cirujano
     */
    @Transactional
    public CirujanoEntity updateCirujano(Long id, CirujanoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar cirujano con id = {}", id);
        cirujanoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El cirujano no existe"));

        if (entity.getNombre() == null || entity.getNombre().isBlank())
            throw new IllegalOperationException("El nombre del cirujano no puede estar vacío");

        entity.setId(id);
        return cirujanoRepository.save(entity);
    }

    /**
     * Eliminar un cirujano por id
     */
    @Transactional
    public void deleteCirujano(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar cirujano con id = {}", id);
        if (!cirujanoRepository.existsById(id))
            throw new EntityNotFoundException("El cirujano no existe");

        cirujanoRepository.deleteById(id);
    }
}

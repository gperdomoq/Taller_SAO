package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.RegistroEstadoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RegistroEstadoService {

    @Autowired
    private RegistroEstadoRepository registroRepository;

    /**
     * Crear un nuevo registro de estado
     */
    @Transactional
    public RegistroEstadoEntity createRegistro(RegistroEstadoEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de un registro de estado");

        if (entity.getFecha() == null)
            throw new IllegalOperationException("La fecha del registro es obligatoria");
        if (entity.getNuevoEstado() == null)
            throw new IllegalOperationException("El nuevo estado es obligatorio");
        // observaciones puede ser opcional

        log.info("Termina proceso de creación de un registro de estado");
        return registroRepository.save(entity);
    }

    /**
     * Obtener todos los registros de estado
     */
    @Transactional
    public List<RegistroEstadoEntity> getRegistros() {
        log.info("Inicia proceso de consultar todos los registros de estado");
        return registroRepository.findAll();
    }

    /**
     * Buscar un registro de estado por ID
     */
    @Transactional
    public RegistroEstadoEntity getRegistro(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el registro de estado con id = {0}", id);
        Optional<RegistroEstadoEntity> reg = registroRepository.findById(id);
        if (reg.isEmpty())
            throw new EntityNotFoundException("Registro de estado no encontrado");
        return reg.get();
    }

    /**
     * Actualizar un registro de estado
     */
    @Transactional
    public RegistroEstadoEntity updateRegistro(Long id, RegistroEstadoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el registro de estado con id = {0}", id);
        Optional<RegistroEstadoEntity> reg = registroRepository.findById(id);
        if (reg.isEmpty())
            throw new EntityNotFoundException("Registro de estado no encontrado");

        if (entity.getFecha() == null)
            throw new IllegalOperationException("La fecha del registro es obligatoria");
        if (entity.getNuevoEstado() == null)
            throw new IllegalOperationException("El nuevo estado es obligatorio");

        entity.setId(id);
        log.info("Termina proceso de actualizar el registro de estado con id = {0}", id);
        return registroRepository.save(entity);
    }

    /**
     * Eliminar un registro de estado
     */
    @Transactional
    public void deleteRegistro(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar el registro de estado con id = {0}", id);
        Optional<RegistroEstadoEntity> reg = registroRepository.findById(id);
        if (reg.isEmpty())
            throw new EntityNotFoundException("Registro de estado no encontrado");

        registroRepository.deleteById(id);
        log.info("Termina proceso de borrar el registro de estado con id = {0}", id);
    }
}
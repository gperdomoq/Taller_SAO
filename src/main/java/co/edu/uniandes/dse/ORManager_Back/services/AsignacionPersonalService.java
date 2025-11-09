package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionPersonalEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AsignacionPersonalRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AsignacionPersonalService {

    @Autowired
    private AsignacionPersonalRepository asignacionPersonalRepository;

    /**
     * Crear una nueva asignación de personal
     */
    @Transactional
    public AsignacionPersonalEntity createAsignacionPersonal(AsignacionPersonalEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de asignación de personal");
        return asignacionPersonalRepository.save(entity);
    }

    /**
     * Obtener todas las asignaciones de personal
     */
    @Transactional
    public List<AsignacionPersonalEntity> getAsignacionesPersonal() {
        log.info("Inicia proceso de consultar todas las asignaciones de personal");
        return asignacionPersonalRepository.findAll();
    }

    /**
     * Buscar una asignación de personal por id
     */
    @Transactional
    public AsignacionPersonalEntity getAsignacionPersonal(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar asignación de personal con id = {}", id);
        return asignacionPersonalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La asignación de personal no existe"));
    }

    /**
     * Actualizar una asignación de personal
     */
    @Transactional
    public AsignacionPersonalEntity updateAsignacionPersonal(Long id, AsignacionPersonalEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar asignación de personal con id = {}", id);
        asignacionPersonalRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("La asignación de personal no existe"));
        entity.setId(id);
        return asignacionPersonalRepository.save(entity);
    }

    /**
     * Eliminar una asignación de personal por id
     */
    @Transactional
    public void deleteAsignacionPersonal(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar asignación de personal con id = {}", id);
        if (!asignacionPersonalRepository.existsById(id))
            throw new EntityNotFoundException("La asignación de personal no existe");

        asignacionPersonalRepository.deleteById(id);
    }
}

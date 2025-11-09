package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.AlertaConflictoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AlertaConflictoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.AsignacionEquipoRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class AlertaConflictoService {

    @Autowired
    private AlertaConflictoRepository alertaRepository;

    @Autowired
    private AsignacionEquipoRepository asignacionRepository;

    private static final String NO_ALERTA = "Alerta no encontrada";

    /**
     * Crear una nueva alerta de conflicto
     */
    @Transactional
    public AlertaConflictoEntity createAlerta(AlertaConflictoEntity entity) throws IllegalOperationException, EntityNotFoundException {
        log.info("Inicia proceso de creación de una alerta de conflicto");
        if (entity.getTipo() == null || entity.getTipo().isEmpty())
            throw new IllegalOperationException("La descripción de la alerta no puede estar vacía");
        if (entity.getAsignacionEquipo() != null && entity.getAsignacionEquipo().getId() != null) {
            AsignacionEquipoEntity asignacionExistente = asignacionRepository.findById(entity.getAsignacionEquipo().getId())
                .orElseThrow(() -> new EntityNotFoundException("Asignación de equipo no encontrada"));
            entity.setAsignacionEquipo(asignacionExistente);
        }
        return alertaRepository.save(entity);
    }

    /**
     * Obtener todas las alertas de conflicto
     */
    @Transactional
    public List<AlertaConflictoEntity> getAlertas() {
        log.info("Inicia proceso de consultar todas las alertas");
        return alertaRepository.findAll();
    }

    /**
     * Buscar una alerta de conflicto
     */
    @Transactional
    public AlertaConflictoEntity getAlerta(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la alerta con id = {0}", id);
        return alertaRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(NO_ALERTA));
    }

    /**
     * Actualizar una alerta de conflicto
     */
    @Transactional
    public AlertaConflictoEntity updateAlerta(Long id, AlertaConflictoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar la alerta con id = {0}", id);
        AlertaConflictoEntity alertaExistente = alertaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(NO_ALERTA));

        if (entity.getTipo() == null || entity.getTipo().isEmpty())
            throw new IllegalOperationException("La descripción de la alerta no puede estar vacía");

        if (entity.getAsignacionEquipo() != null && entity.getAsignacionEquipo().getId() != null) {
            entity.setAsignacionEquipo(asignacionRepository.findById(entity.getAsignacionEquipo().getId())
                .orElseThrow(() -> new EntityNotFoundException("Asignación de equipo no encontrada"))
            );
        } else {
            entity.setAsignacionEquipo(alertaExistente.getAsignacionEquipo());
        }
        entity.setId(id);
        return alertaRepository.save(entity);
    }

    /**
     * Eliminar una alerta de conflicto
     */
    @Transactional
    public void deleteAlerta(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar la alerta con id = {0}", id);
        if (!alertaRepository.existsById(id))
            throw new EntityNotFoundException(NO_ALERTA);

        alertaRepository.deleteById(id);
    }

}

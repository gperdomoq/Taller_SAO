package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.AlertaConflictoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AlertaConflictoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.AsignacionEquipoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AsignacionEquipoAlertaConflictoService {

    @Autowired
    private AsignacionEquipoRepository asignacionEquipoRepository;

    @Autowired
    private AlertaConflictoRepository alertaConflictoRepository;

    private static final String NO_ASIGNACION = "Asignación de equipo no encontrada";

    /**
     * Asocia una alerta a una asignación de equipo
     */
    @Transactional
    public AlertaConflictoEntity createAlertaForAsignacion(Long asignacionId, AlertaConflictoEntity alerta) 
        throws EntityNotFoundException {
        AsignacionEquipoEntity asignacion = asignacionEquipoRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException("Asignación de equipo no encontrada"));

        alerta.setAsignacionEquipo(asignacion);
        asignacion.getAlertas().add(alerta);

        return alertaConflictoRepository.save(alerta);
        }


    /**
     * Obtiene todas las alertas asociadas a una asignación de equipo
     */
    @Transactional
    public List<AlertaConflictoEntity> getAlertasByAsignacion(Long asignacionId) 
            throws EntityNotFoundException {
        AsignacionEquipoEntity asignacion = asignacionEquipoRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException(NO_ASIGNACION));

        return asignacion.getAlertas();
    }

    @Transactional
    public AlertaConflictoEntity getAlertaByAsignacion(Long asignacionId, Long alertaId)
            throws EntityNotFoundException {
        
        AsignacionEquipoEntity asignacion = asignacionEquipoRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException("Asignación de equipo no encontrada"));

        AlertaConflictoEntity alerta = alertaConflictoRepository.findById(alertaId)
                .orElseThrow(() -> new EntityNotFoundException("Alerta de conflicto no encontrada"));

        if (!asignacion.getAlertas().contains(alerta)) {
            throw new EntityNotFoundException("La alerta no está asociada a esta asignación");
        }

        return alerta;
    }


    /**
     * Reemplaza las alertas de una asignación con una nueva lista
     */
    @Transactional
    public List<AlertaConflictoEntity> replaceAlertas(Long asignacionId, List<AlertaConflictoEntity> nuevasAlertas)
            throws EntityNotFoundException {
        AsignacionEquipoEntity asignacion = asignacionEquipoRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException(NO_ASIGNACION));

        for (AlertaConflictoEntity alerta : nuevasAlertas) {
            alerta.setAsignacionEquipo(asignacion);
        }

        asignacion.setAlertas(nuevasAlertas);
        asignacionEquipoRepository.save(asignacion);

        return nuevasAlertas;
    }

    /**
     * Elimina la relación entre una alerta y una asignación
     */
    @Transactional
    public void removeAlertaFromAsignacion(Long asignacionId, Long alertaId) 
            throws EntityNotFoundException {
        AsignacionEquipoEntity asignacion = asignacionEquipoRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException(NO_ASIGNACION));

        AlertaConflictoEntity alerta = alertaConflictoRepository.findById(alertaId)
                .orElseThrow(() -> new EntityNotFoundException("Alerta de conflicto no encontrada"));

        if (!asignacion.getAlertas().contains(alerta)) {
            throw new EntityNotFoundException("La alerta no está asociada a esta asignación");
        }

        asignacion.getAlertas().remove(alerta);
        alerta.setAsignacionEquipo(null);

        alertaConflictoRepository.save(alerta);
    }
}

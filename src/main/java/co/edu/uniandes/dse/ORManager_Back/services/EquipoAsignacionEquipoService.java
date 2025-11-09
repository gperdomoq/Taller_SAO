package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AsignacionEquipoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.EquipoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EquipoAsignacionEquipoService {

    @Autowired
    private AsignacionEquipoRepository asignacionEquipoRepository;

    @Autowired
    private EquipoRepository equipoRepository;

    private static final String NO_ASIGNACION = "Asignación no encontrada";
    private static final String NO_EQUIPO = "Equipo no encontrado";

    /**
     * Asocia una nueva asignación a un equipo
     */
    @Transactional
    public AsignacionEquipoEntity addAsignacion(Long equipoId, AsignacionEquipoEntity nuevaAsignacion) 
            throws EntityNotFoundException {
        EquipoEntity equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new EntityNotFoundException("No existe el equipo"));

        nuevaAsignacion.setEquipo(equipo);
        asignacionEquipoRepository.save(nuevaAsignacion);

        equipo.getAsignaciones().add(nuevaAsignacion);
        equipoRepository.save(equipo);

        return nuevaAsignacion;
    }



    /**
     * Obtiene todas las asignaciones de un equipo
     */
    @Transactional
    public List<AsignacionEquipoEntity> getAsignaciones(Long equipoId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar asignaciones del equipo con id = {}", equipoId);

        EquipoEntity equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_EQUIPO));
        
        log.info("Termina proceso de consultar asignaciones del equipo con id = {}", equipoId);
        return equipo.getAsignaciones();
    }
    
    /**
     * Obtiene una asignación específica de un equipo
     */
    @Transactional
    public AsignacionEquipoEntity getAsignacion(Long equipoId, Long asignacionId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar asignación con id = {} del equipo con id = {}", asignacionId, equipoId);

        EquipoEntity equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_EQUIPO));

        AsignacionEquipoEntity asignacion = asignacionEquipoRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException(NO_ASIGNACION));
        if (!equipo.getAsignaciones().contains(asignacion)) {
            throw new EntityNotFoundException("La asignación no pertenece al equipo");
        }
        log.info("Termina proceso de consultar asignación con id = {} del equipo con id = {}", asignacionId, equipoId);
        return asignacion;
    }

    /**
     * Edita/actualiza una asignación específica de un equipo
     */
    @Transactional
    public AsignacionEquipoEntity updateAsignacion(Long equipoId, Long asignacionId, AsignacionEquipoEntity asignacionActualizada) 
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar asignación con id = {} del equipo con id = {}", asignacionId, equipoId);

        EquipoEntity equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_EQUIPO));

        AsignacionEquipoEntity asignacion = asignacionEquipoRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException(NO_ASIGNACION));

        if (!equipo.getAsignaciones().contains(asignacion)) {
            throw new IllegalOperationException("La asignación no pertenece al equipo");
        }

        asignacion.setFechaInicio(asignacionActualizada.getFechaInicio());
        asignacion.setFechaFin(asignacionActualizada.getFechaFin());
        
        asignacionEquipoRepository.save(asignacion);
        
        log.info("Termina proceso de actualizar asignación con id = {} del equipo con id = {}", asignacionId, equipoId);
        return asignacion;
    }

    /**
     * Desasocia una asignación de un equipo
     */
    @Transactional
    public void removeAsignacion(Long equipoId, Long asignacionId) throws EntityNotFoundException {
        log.info("Inicia proceso de eliminar asignación con id = {} del equipo con id = {}", asignacionId, equipoId);

        EquipoEntity equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_EQUIPO));

        AsignacionEquipoEntity asignacion = asignacionEquipoRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException(NO_ASIGNACION));

        if (!equipo.getAsignaciones().contains(asignacion)) 
            throw new EntityNotFoundException("La asignación no pertenece al equipo");

        equipo.getAsignaciones().remove(asignacion);
        asignacionEquipoRepository.delete(asignacion);
        log.info("Termina proceso de eliminar asignación con id = {} del equipo con id = {}", asignacionId, equipoId);
    }
}

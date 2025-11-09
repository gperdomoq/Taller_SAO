package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.AlertaConflictoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AsignacionEquipoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.EquipoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AsignacionEquipoService {

    @Autowired
    private AsignacionEquipoRepository asignacionRepository;

    @Autowired
    private EquipoRepository equipoRepository;

    @Autowired
    private CirugiaRepository cirugiaRepository;

    private static final String NO_FECHA = "La fecha de asignación no puede estar vacía";
    private static final String NO_ASIGNACION = "Asignación no encontrada";

    @Transactional
    public AsignacionEquipoEntity createAsignacion(AsignacionEquipoEntity entity) throws IllegalOperationException, EntityNotFoundException {
        log.info("Inicia proceso de creación de una asignación de equipo");
        if (entity.getFechaInicio() == null)
            throw new IllegalOperationException(NO_FECHA);
        if (entity.getFechaFin() == null)
            throw new IllegalOperationException(NO_FECHA);
            if (entity.getEquipo() != null && entity.getEquipo().getId() != null) {
            entity.setEquipo(
                equipoRepository.findById(entity.getEquipo().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Equipo no encontrado"))
            );
        }

        if (entity.getCirugia() != null && entity.getCirugia().getId() != null) {
            entity.setCirugia(
                cirugiaRepository.findById(entity.getCirugia().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"))
            );
        }

        validarConflictoEquipo(entity);
        validarConflictoCirugias(entity);
        return asignacionRepository.save(entity);
    }

    @Transactional
    public List<AsignacionEquipoEntity> getAsignaciones() {
        log.info("Inicia proceso de consultar todas las asignaciones");
        return asignacionRepository.findAll();
    }

    @Transactional
    public AsignacionEquipoEntity getAsignacion(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la asignación con id = {0}", id);
        return asignacionRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(NO_ASIGNACION));
    }

    @Transactional
    public AsignacionEquipoEntity updateAsignacion(Long id, AsignacionEquipoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar la asignación con id = {}", id);
        Optional<AsignacionEquipoEntity> asignacionEquipoEntity = asignacionRepository.findById(id);
        if (asignacionEquipoEntity.isEmpty())
            throw new EntityNotFoundException(NO_ASIGNACION);

        if (entity.getFechaInicio() == null)
            throw new IllegalOperationException(NO_FECHA);

        if (entity.getFechaFin() == null)
            throw new IllegalOperationException(NO_FECHA);
        
        if (entity.getEquipo() == null || entity.getEquipo().getId() == null) {
            throw new EntityNotFoundException("Equipo no encontrado");
        }
        entity.setEquipo(
            equipoRepository.findById(entity.getEquipo().getId())
                .orElseThrow(() -> new EntityNotFoundException("Equipo no encontrado"))
        );

        if (entity.getCirugia() == null || entity.getCirugia().getId() == null) {
            throw new EntityNotFoundException("Cirugía no encontrada");
        }
        entity.setCirugia(
            cirugiaRepository.findById(entity.getCirugia().getId())
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"))
        );

        entity.setId(id);
        validarConflictoEquipo(entity);
        validarConflictoCirugias(entity);
        return asignacionRepository.save(entity);
    }

    @Transactional
    public void deleteAsignacion(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar la asignación con id = {0}", id);
        if (!asignacionRepository.existsById(id))
            throw new EntityNotFoundException(NO_ASIGNACION);

        asignacionRepository.deleteById(id);
    }

    private void validarConflictoEquipo(AsignacionEquipoEntity nuevaAsignacion) {
        List<AsignacionEquipoEntity> todas = asignacionRepository.findAll();

        for (AsignacionEquipoEntity asignacionExistente : todas) {
            if (nuevaAsignacion.getId() != null &&
                    nuevaAsignacion.getId().equals(asignacionExistente.getId())) {
                continue;
            }

            if (asignacionExistente.getEquipo() != null &&
                nuevaAsignacion.getEquipo() != null &&
                asignacionExistente.getEquipo().equals(nuevaAsignacion.getEquipo())) {

                boolean solapan =
                        nuevaAsignacion.getFechaInicio().isBefore(asignacionExistente.getFechaFin()) &&
                        nuevaAsignacion.getFechaFin().isAfter(asignacionExistente.getFechaInicio());

                if (solapan) {
                    AlertaConflictoEntity alerta = new AlertaConflictoEntity();
                    alerta.setTipo("EQUIPO_RESERVADO");
                    alerta.setMensaje("El equipo ya está asignado en ese rango horario");
                    alerta.setAsignacionEquipo(nuevaAsignacion);

                    nuevaAsignacion.getAlertas().add(alerta);
                }
            }
        }
    }

    private void validarConflictoCirugias(AsignacionEquipoEntity nuevaAsignacion) {
        if (nuevaAsignacion.getCirugia() == null) return;

        CirugiaEntity cirugiaNueva = nuevaAsignacion.getCirugia();
        List<AsignacionEquipoEntity> todas = asignacionRepository.findAll();

        for (AsignacionEquipoEntity asignacionExistente : todas) {
            if ((asignacionExistente.getCirugia() == null) || (cirugiaNueva.getId() != null &&
                    cirugiaNueva.getId().equals(asignacionExistente.getCirugia().getId()))) {
                continue;
            }

            boolean solapan =
                    cirugiaNueva.getHoraInicio().isBefore(asignacionExistente.getCirugia().getHoraFin()) &&
                    cirugiaNueva.getHoraFin().isAfter(asignacionExistente.getCirugia().getHoraInicio());

            if (solapan) {
                AlertaConflictoEntity alerta = new AlertaConflictoEntity();
                alerta.setTipo("SOLAPAMIENTO_CIRUGIA");
                alerta.setMensaje("La cirugía " + asignacionExistente.getCirugia().getId() + " se solapa con esta.");
                alerta.setAsignacionEquipo(nuevaAsignacion);

                nuevaAsignacion.getAlertas().add(alerta);
            }
        }
    }

}

package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.TurnoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CirugiaTurnoService {

    @Autowired
    private CirugiaRepository cirugiaRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    private static final String NO_CIRUGIA = "Cirugía no encontrada";
    private static final String NO_TURNO = "Turno no encontrado";

    /**
     * Asocia un Turno existente a una Cirugía
     */
    @Transactional
    public TurnoEntity addTurno(Long cirugiaId, Long turnoId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de asociar el turno con id = {} a la cirugía con id = {}", turnoId, cirugiaId);

        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(turnoId);

        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(NO_CIRUGIA);
        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);
        
        if (turnoEntity.get().getTipoTurno() == TurnoEntity.TipoTurno.DESCANSO) {
            throw new IllegalOperationException("No se pueden asignar cirugías a un turno de descanso");
        }

        cirugiaEntity.get().getTurnos().add(turnoEntity.get());
        turnoEntity.get().getCirugias().add(cirugiaEntity.get());

        if (turnoEntity.get().getTipoTurno() == TurnoEntity.TipoTurno.ACTIVO) {
            turnoEntity.get().setTipoTurno(TurnoEntity.TipoTurno.CIRUGIA);
        }

        log.info("Finaliza proceso de asociar el turno con id = {} a la cirugía con id = {}", turnoId, cirugiaId);
        return turnoEntity.get();
    }

    /**
     * Obtiene todos los turnos asociados a una cirugía
     */
    @Transactional
    public List<TurnoEntity> getTurnos(Long cirugiaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar los turnos de la cirugía con id = {}", cirugiaId);

        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(NO_CIRUGIA);

        return cirugiaEntity.get().getTurnos();
    }

    /**
     * Obtiene un turno asociado a una cirugía
     */
    @Transactional
    public TurnoEntity getTurno(Long cirugiaId, Long turnoId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar el turno con id = {} de la cirugía con id = {}", turnoId, cirugiaId);

        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(turnoId);

        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(NO_CIRUGIA);
        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);

        if (!cirugiaEntity.get().getTurnos().contains(turnoEntity.get()))
            throw new IllegalOperationException("El turno no está asociado a la cirugía");

        return turnoEntity.get();
    }

    /**
     * Reemplaza los turnos de una cirugía
     */
    @Transactional
    public List<TurnoEntity> replaceTurnos(Long cirugiaId, List<TurnoEntity> turnos) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de reemplazar los turnos de la cirugía con id = {}", cirugiaId);

        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(NO_CIRUGIA);

        for (TurnoEntity t : turnos) {
            if (turnoRepository.findById(t.getId()).isEmpty())
                throw new EntityNotFoundException(NO_TURNO);
            if (t.getTipoTurno() == TurnoEntity.TipoTurno.DESCANSO) {
                throw new IllegalOperationException("No se pueden asignar turnos de descanso a una cirugía");
            }
        }

        cirugiaEntity.get().setTurnos(turnos);

        for (TurnoEntity t : turnos) {
            if (t.getTipoTurno() == TurnoEntity.TipoTurno.ACTIVO) {
                t.setTipoTurno(TurnoEntity.TipoTurno.CIRUGIA);
            }
        }

        return cirugiaEntity.get().getTurnos();
    }

    /**
     * Elimina un turno de una cirugía
     */
    @Transactional
    public void removeTurno(Long cirugiaId, Long turnoId) throws EntityNotFoundException {
        log.info("Inicia proceso de eliminar el turno con id = {} de la cirugía con id = {}", turnoId, cirugiaId);

        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(turnoId);

        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(NO_CIRUGIA);
        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);

        cirugiaEntity.get().getTurnos().remove(turnoEntity.get());
        turnoEntity.get().getCirugias().remove(cirugiaEntity.get()); 

        if (turnoEntity.get().getCirugias().isEmpty() && turnoEntity.get().getTipoTurno() == TurnoEntity.TipoTurno.CIRUGIA) {
            turnoEntity.get().setTipoTurno(TurnoEntity.TipoTurno.ACTIVO);
        }

        log.info("Finaliza proceso de eliminar el turno con id = {} de la cirugía con id = {}", turnoId, cirugiaId);
    }
}

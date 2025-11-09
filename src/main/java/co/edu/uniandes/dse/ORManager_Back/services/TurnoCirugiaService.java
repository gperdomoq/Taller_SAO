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
public class TurnoCirugiaService {

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private CirugiaRepository cirugiaRepository;

    private static final String NO_TURNO = "Turno no encontrado";
    private static final String NO_CIRUGIA = "Cirugia no encontrada";

    /**
     * Asocia una cirugía existente a un turno
     */
    @Transactional
    public CirugiaEntity addCirugia(Long turnoId, Long cirugiaId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de asociar la cirugía con id = {} al turno con id = {}", cirugiaId, turnoId);

        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(turnoId);
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);

        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(NO_CIRUGIA);
        
        if (turnoEntity.get().getTipoTurno() == TurnoEntity.TipoTurno.CIRUGIA) {
            throw new IllegalOperationException("No se pueden asignar cirugías a un turno de descanso");
        }

        turnoEntity.get().getCirugias().add(cirugiaEntity.get());
        cirugiaEntity.get().getTurnos().add(turnoEntity.get()); 

        if (turnoEntity.get().getTipoTurno() == TurnoEntity.TipoTurno.ACTIVO) {
            turnoEntity.get().setTipoTurno(TurnoEntity.TipoTurno.CIRUGIA);
        }
        
        log.info("Finaliza proceso de asociar la cirugía con id = {} al turno con id = {}", cirugiaId, turnoId);
        return cirugiaEntity.get();
    }

    /**
     * Obtiene todas las cirugías asociadas a un turno
     */
    @Transactional
    public List<CirugiaEntity> getCirugias(Long turnoId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar cirugías del turno con id = {}", turnoId);

        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(turnoId);
        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);

        return turnoEntity.get().getCirugias();
    }

    /**
     * Obtiene una cirugía asociada a un turno
     */
    @Transactional
    public CirugiaEntity getCirugia(Long turnoId, Long cirugiaId) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de consultar la cirugía con id = {} del turno con id = {}", cirugiaId, turnoId);

        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(turnoId);
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);

        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(NO_CIRUGIA);

        if (!turnoEntity.get().getCirugias().contains(cirugiaEntity.get()))
            throw new IllegalOperationException("La cirugía no está asociada al turno");

        return cirugiaEntity.get();
    }

    /**
     * Reemplaza las cirugías de un turno
     */
    @Transactional
    public List<CirugiaEntity> replaceCirugias(Long turnoId, List<CirugiaEntity> cirugias) throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de reemplazar cirugías del turno con id = {}", turnoId);

        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(turnoId);
        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);

        for (CirugiaEntity c : cirugias) {
            if (cirugiaRepository.findById(c.getId()).isEmpty())
                throw new EntityNotFoundException(NO_CIRUGIA);
        }

        if (turnoEntity.get().getTipoTurno() == TurnoEntity.TipoTurno.DESCANSO && !cirugias.isEmpty()) {
            throw new IllegalOperationException("Un turno de descanso no puede tener cirugías");
        }

        turnoEntity.get().setCirugias(cirugias);

        if (!cirugias.isEmpty()) {
            turnoEntity.get().setTipoTurno(TurnoEntity.TipoTurno.CIRUGIA);
        } else if (cirugias.isEmpty() && turnoEntity.get().getTipoTurno() == TurnoEntity.TipoTurno.CIRUGIA) {
            turnoEntity.get().setTipoTurno(TurnoEntity.TipoTurno.ACTIVO); 
        }
        return turnoEntity.get().getCirugias();
    }

    /**
     * Elimina una cirugía de un turno
     */
    @Transactional
    public void removeCirugia(Long turnoId, Long cirugiaId) throws EntityNotFoundException {
        log.info("Inicia proceso de eliminar cirugía con id = {} del turno con id = {}", cirugiaId, turnoId);

        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(turnoId);
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);

        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(NO_CIRUGIA);

        turnoEntity.get().getCirugias().remove(cirugiaEntity.get());
        cirugiaEntity.get().getTurnos().remove(turnoEntity.get()); 

        if (turnoEntity.get().getCirugias().isEmpty() && turnoEntity.get().getTipoTurno() == TurnoEntity.TipoTurno.CIRUGIA) {
            turnoEntity.get().setTipoTurno(TurnoEntity.TipoTurno.ACTIVO);
        }
    }
}

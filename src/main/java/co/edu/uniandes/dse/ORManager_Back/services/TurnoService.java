package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.TurnoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TurnoService {

    @Autowired
    private TurnoRepository turnoRepository;

    private static final String NO_FECHA = "La fecha del turno no puede estar vacía";
    private static final String NO_TURNO = "Turno no encontrado";

    /**
     * Crear un nuevo turno
     */
    @Transactional
    public TurnoEntity createTurno(TurnoEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de un turno");
        if (entity.getInicioTurno() == null)
            throw new IllegalOperationException(NO_FECHA);
        if (entity.getFinTurno() == null)
            throw new IllegalOperationException(NO_FECHA);

        return turnoRepository.save(entity);
    }

    /**
     * Obtener todos los turnos
     */

    @Transactional
    public List<TurnoEntity> getTurnos() {
        log.info("Inicia proceso de consultar todos los turnos");
        return turnoRepository.findAll();
    }

    /**
     * Buscar un turno por ID
     */
    @Transactional
    public TurnoEntity getTurno(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el turno con id = {0}", id);
        return turnoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(NO_TURNO));
    }

    /**
     * Actualizar un turno
     */
    @Transactional
    public TurnoEntity updateTurno(Long id, TurnoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el turno con id = {0}", id);
        Optional<TurnoEntity> turnoEntity = turnoRepository.findById(id);
        if (turnoEntity.isEmpty())
            throw new EntityNotFoundException(NO_TURNO);

        if (entity.getInicioTurno() == null)
            throw new IllegalOperationException(NO_FECHA);
            
        if (entity.getFinTurno() == null)
            throw new IllegalOperationException(NO_FECHA);

        entity.setId(id);
        return turnoRepository.save(entity);
    }

    /**
     * Eliminar un turno
     */
    @Transactional
    public void deleteTurno(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar el turno con id = {0}", id);
        if (!turnoRepository.existsById(id))
            throw new EntityNotFoundException(NO_TURNO);

        turnoRepository.deleteById(id);
    }


}

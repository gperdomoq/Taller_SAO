package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AgendaCirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PacienteRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.QuirofanoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CirugiaService {

    @Autowired
    private CirugiaRepository cirugiaRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private QuirofanoRepository quirofanoRepository;

    @Autowired
    private AgendaCirugiaRepository agendaRepository;

    /**
     * Crear una nueva cirugía
     */
    @Transactional
    public CirugiaEntity createCirugia(CirugiaEntity entity) throws IllegalOperationException, EntityNotFoundException {
        log.info("Inicia proceso de creación de una cirugía");

        validarCampos(entity);
        validarHoras(entity);

        if (entity.getProcedimiento() == null || entity.getProcedimiento().isEmpty())
            throw new IllegalOperationException("El procedimiento es obligatorio");
        if (entity.getFecha() == null)
            throw new IllegalOperationException("La fecha de la cirugía es obligatoria");
        if (entity.getHoraInicio() == null)
            throw new IllegalOperationException("La hora de inicio es obligatoria");
        if (entity.getHoraFin() == null)
            throw new IllegalOperationException("La hora de fin es obligatoria");
        //if (entity.getHoraInicioReal() == null)
        //    throw new IllegalOperationException("La hora de inicio real es obligatoria");
        //if (entity.getHoraFinReal() == null)
        //    throw new IllegalOperationException("La hora de fin real es obligatoria");
        if (entity.getDuracionEstimadaMin() <= 0)
            throw new IllegalOperationException("La duración estimada debe ser mayor a 0");
        
        if (entity.getQuirofano() != null && entity.getQuirofano().getId() != null) {
            entity.setQuirofano(quirofanoRepository.findById(entity.getQuirofano().getId())
                .orElseThrow(() -> new EntityNotFoundException("Quirófano no encontrado")));
        }

        if (entity.getPaciente() != null && entity.getPaciente().getId() != null) {
            entity.setPaciente(pacienteRepository.findById(entity.getPaciente().getId())
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado")));
        }

        if (entity.getAgenda() != null && entity.getAgenda().getId() != null) {
            entity.setAgenda(agendaRepository.findById(entity.getAgenda().getId())
                .orElseThrow(() -> new EntityNotFoundException("Agenda no encontrada")));
        }


        log.info("Termina proceso de creación de una cirugía");
        return cirugiaRepository.save(entity);
    }

    /**
     * Obtener todas las cirugías
     */
    @Transactional
    public List<CirugiaEntity> getCirugias() {
        log.info("Inicia proceso de consultar todas las cirugías");
        return cirugiaRepository.findAll();
    }

    /**
     * Buscar una cirugía por ID
     */
    @Transactional
    public CirugiaEntity getCirugia(Long cirugiaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la cirugia con id = {}", cirugiaId);
        return cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));
    } 

    @Transactional
    public CirugiaEntity updateCirugia(Long cirugiaId, CirugiaEntity cirugia)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar la cirugía con id = {}", cirugiaId);

        cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        validarCampos(cirugia);
        validarHoras(cirugia);
        
        if (cirugia.getProcedimiento() == null || cirugia.getProcedimiento().isEmpty())
            throw new IllegalOperationException("El procedimiento es obligatorio");
        if (cirugia.getFecha() == null)
            throw new IllegalOperationException("La fecha de la cirugía es obligatoria");
        if (cirugia.getHoraInicio() == null)
            throw new IllegalOperationException("La hora de inicio es obligatoria");
        if (cirugia.getHoraFin() == null)
            throw new IllegalOperationException("La hora de fin es obligatoria");
        if (cirugia.getHoraInicioReal() == null)
            throw new IllegalOperationException("La hora de inicio real es obligatoria");
        if (cirugia.getHoraFinReal() == null)
            throw new IllegalOperationException("La hora de fin real es obligatoria");
        if (cirugia.getDuracionEstimadaMin() <= 0)
            throw new IllegalOperationException("La duración estimada debe ser mayor a 0");

        cirugia.setId(cirugiaId);
        return cirugiaRepository.save(cirugia);
    }

    @Transactional
    public void deleteCirugia(Long cirugiaId) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar la cirugía con id = {}", cirugiaId);

        if (!cirugiaRepository.existsById(cirugiaId))
            throw new EntityNotFoundException("Cirugía no encontrada");

        cirugiaRepository.deleteById(cirugiaId);
    }

    private void validarCampos(CirugiaEntity cirugia) throws IllegalOperationException {
        if (cirugia.getProcedimiento() == null || cirugia.getProcedimiento().trim().isEmpty()) {
            throw new IllegalOperationException("El procedimiento no puede ser nulo o vacío");
        }
        if (cirugia.getFecha() == null) {
            throw new IllegalOperationException("La fecha no puede ser nula");
        }
    }

    private void validarHoras(CirugiaEntity cirugia) throws IllegalOperationException {
        if (cirugia.getHoraInicio() == null || cirugia.getHoraFin() == null) {
            throw new IllegalOperationException("Las horas no pueden ser nulas");
        }
        if (!cirugia.getHoraFin().isAfter(cirugia.getHoraInicio())) {
            throw new IllegalOperationException("La hora fin debe ser posterior a la hora inicio");
        }
    }
}

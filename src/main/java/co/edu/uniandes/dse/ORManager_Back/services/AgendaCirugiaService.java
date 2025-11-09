package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.AgendaCirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AgendaCirugiaRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AgendaCirugiaService {

    @Autowired
    private AgendaCirugiaRepository agendaRepository;

    @Transactional
    public AgendaCirugiaEntity createAgenda(AgendaCirugiaEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de agenda de cirugías");
        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre de la agenda no puede estar vacío");

        return agendaRepository.save(entity);
    }

    @Transactional
    public List<AgendaCirugiaEntity> getAgendas() {
        log.info("Inicia proceso de consulta de todas las agendas");
        return agendaRepository.findAll();
    }

    @Transactional
    public AgendaCirugiaEntity getAgenda(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consulta de agenda con id = {0}", id);
        Optional<AgendaCirugiaEntity> agenda = agendaRepository.findById(id);
        if (agenda.isEmpty())
            throw new EntityNotFoundException("Agenda no encontrada");
        return agenda.get();
    }

    @Transactional
    public AgendaCirugiaEntity updateAgenda(Long id, AgendaCirugiaEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualización de agenda con id = {0}", id);
        Optional<AgendaCirugiaEntity> agenda = agendaRepository.findById(id);
        if (agenda.isEmpty())
            throw new EntityNotFoundException("Agenda no encontrada");

        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre de la agenda no puede estar vacío");

        entity.setId(id);
        return agendaRepository.save(entity);
    }

    @Transactional
    public void deleteAgenda(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrado de agenda con id = {0}", id);
        if (!agendaRepository.existsById(id))
            throw new EntityNotFoundException("Agenda no encontrada");
        agendaRepository.deleteById(id);
    }
}
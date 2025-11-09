package co.edu.uniandes.dse.ORManager_Back.services;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.PacienteRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    // Helper para evitar dependencias extra
    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    @Transactional
    public PacienteEntity createPaciente(PacienteEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de paciente");

        if (isBlank(entity.getNombre()))
            throw new IllegalOperationException("El nombre del paciente no puede estar vacío");

        if (isBlank(entity.getContacto()))
            throw new IllegalOperationException("El contacto del paciente no puede estar vacío");

        return pacienteRepository.save(entity);
    }

    @Transactional
    public List<PacienteEntity> getPacientes() {
        log.info("Inicia proceso de consulta de todos los pacientes");
        return pacienteRepository.findAll();
    }

    @Transactional
    public PacienteEntity getPaciente(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consulta de paciente con id = {}", id);
        Optional<PacienteEntity> paciente = pacienteRepository.findById(id);
        if (paciente.isEmpty())
            throw new EntityNotFoundException("Paciente no encontrado");
        return paciente.get();
    }

    @Transactional
    public PacienteEntity updatePaciente(Long id, PacienteEntity entity)
        throws EntityNotFoundException, IllegalOperationException {
    log.info("Inicia proceso de actualización de paciente con id = {}", id);

    PacienteEntity existente = pacienteRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("No se encuentra paciente para ser actualizado"));

    if (isBlank(entity.getNombre()))
        throw new IllegalOperationException("El nombre del paciente no puede estar vacío");

    if (isBlank(entity.getContacto()))
        throw new IllegalOperationException("El contacto del paciente no puede estar vacío");

    // Actualizamos solo campos simples, no relaciones
    existente.setNombre(entity.getNombre());
    existente.setContacto(entity.getContacto());
    existente.setNoHistoria(entity.getNoHistoria());

    return pacienteRepository.save(existente);
}


    @Transactional
    public void deletePaciente(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrado de paciente con id = {}", id);
        if (!pacienteRepository.existsById(id))
            throw new EntityNotFoundException("No se encuentra el id del paciente para ser eliminado");
        pacienteRepository.deleteById(id);
    }
}

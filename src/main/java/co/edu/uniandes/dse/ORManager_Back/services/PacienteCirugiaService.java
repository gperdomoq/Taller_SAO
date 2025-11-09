package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PacienteRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class PacienteCirugiaService {

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private CirugiaRepository cirugiaRepository;

   
    public CirugiaEntity addCirugia(Long pacienteId, Long cirugiaId) throws EntityNotFoundException {
        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado por el id"));
        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        // Romper vínculo previo de la cirugía (si existía)
        if (cirugia.getPaciente() != null && cirugia.getPaciente().getCirugias() != null) {
            cirugia.getPaciente().getCirugias().remove(cirugia);
        }

        
        cirugia.setPaciente(paciente);
        
        if (paciente.getCirugias() == null) {
            paciente.setCirugias(new ArrayList<>());
        }
        if (!paciente.getCirugias().contains(cirugia)) {
            paciente.getCirugias().add(cirugia);
        }

        // Persistir cambios en el lado dueño y paciente para que sean visibles inmediatamente
        cirugiaRepository.save(cirugia);
        pacienteRepository.save(paciente);

        log.info("Asociada cirugía id={} al paciente id={}", cirugiaId, pacienteId);
        return cirugia;
    }

    /** Obtener todas las cirugías de un paciente */
    @Transactional
    public List<CirugiaEntity> getCirugias(Long pacienteId) throws EntityNotFoundException {
        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado para cirugias"));
        return paciente.getCirugias() == null ? new ArrayList<>() : paciente.getCirugias();
    }

    /** Obtener una cirugía específica  */
    @Transactional
    public CirugiaEntity getCirugia(Long pacienteId, Long cirugiaId) throws EntityNotFoundException {
        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado para una cirugia"));

        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada por el id"));

        if (paciente.getCirugias() == null || !paciente.getCirugias().contains(cirugia)) {
            throw new EntityNotFoundException("La cirugía no está asociada al paciente");
        }
        return cirugia;
    }

    /**
     * Reemplaza las cirugías asociadas al paciente por la lista de IDs recibida.
     */
    @Transactional
    public List<CirugiaEntity> replaceCirugias(Long pacienteId, List<Long> cirugiaIds) throws EntityNotFoundException {
        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado para reemplazar cirugias"));

        // Romper asociaciones previas (lado dueño = cirugia)
        if (paciente.getCirugias() != null) {
            // copia para evitar ConcurrentModification
            List<CirugiaEntity> actuales = new ArrayList<>(paciente.getCirugias());
            for (CirugiaEntity c : actuales) {
                c.setPaciente(null);
                cirugiaRepository.save(c);
            }
            paciente.getCirugias().clear();
        } else {
            paciente.setCirugias(new ArrayList<>());
        }

        // Asociar nuevas cirugías por id
        List<CirugiaEntity> nuevos = new ArrayList<>();
        for (Long id : cirugiaIds) {
            CirugiaEntity c = cirugiaRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Cirugía con id " + id + " no encontrada"));

            // si la cirugía ya estaba ligada a otro paciente, quitarla de ese paciente
            if (c.getPaciente() != null && c.getPaciente().getCirugias() != null) {
                c.getPaciente().getCirugias().remove(c);
            }

            c.setPaciente(paciente);
            c = cirugiaRepository.save(c); 
            paciente.getCirugias().add(c);
            nuevos.add(c);
        }

        pacienteRepository.save(paciente); // asegurar persistencia del paciente
        log.info("Reemplazadas cirugías del paciente id={} por {}", pacienteId, cirugiaIds);
        return nuevos;
    }

 
    @Transactional
    public void removeCirugia(Long pacienteId, Long cirugiaId) throws EntityNotFoundException {
        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado para remover cirugia"));
        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada para ser removida"));

        if (paciente.getCirugias() == null || !paciente.getCirugias().remove(cirugia)) {
            throw new EntityNotFoundException("La cirugía no estaba asociada al paciente");
        }

        cirugia.setPaciente(null);
        cirugiaRepository.save(cirugia);
        pacienteRepository.save(paciente);
        log.info("Eliminada asociación de cirugía id={} con paciente id={}", cirugiaId, pacienteId);
    }
}


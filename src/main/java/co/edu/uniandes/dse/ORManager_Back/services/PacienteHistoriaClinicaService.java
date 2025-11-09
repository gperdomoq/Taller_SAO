package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.HistoriaClinicaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PacienteRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class PacienteHistoriaClinicaService {

    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private HistoriaClinicaRepository historiaRepository;

    public HistoriaClinicaEntity setHistoria(Long pacienteId, Long historiaId) throws EntityNotFoundException {
        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
            .orElseThrow(() -> new EntityNotFoundException("Paciente no se enceuntra en base de datos para historia clinica"));
        HistoriaClinicaEntity historia = historiaRepository.findById(historiaId)
            .orElseThrow(() -> new EntityNotFoundException("Historia clínica no encontrada"));

        // Rompe relación si existe
        if (paciente.getHistorial() != null) {
            paciente.getHistorial().setPaciente(null);
        }

        paciente.setHistorial(historia);
        historia.setPaciente(paciente);

        log.info("Asignada historia clínica id={} al paciente id={}", historiaId, pacienteId);
        return historia;
    }

    @Transactional(readOnly = true)
    public HistoriaClinicaEntity getHistoria(Long pacienteId) throws EntityNotFoundException {
        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
            .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado por id"));
        if (paciente.getHistorial() == null) {
            throw new EntityNotFoundException("El paciente no tiene historia clínica asociada");
        }
        return paciente.getHistorial();
    }

    public HistoriaClinicaEntity replaceHistoria(Long pacienteId, Long historiaId) throws EntityNotFoundException {
        return setHistoria(pacienteId, historiaId);
    }

    public void removeHistoria(Long pacienteId) throws EntityNotFoundException {
        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
            .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado con el id suministrado"));
        HistoriaClinicaEntity historia = paciente.getHistorial();
        if (historia == null) {
            throw new EntityNotFoundException("El paciente no tiene historia clínica asociada para ser removida");
        }

        paciente.setHistorial(null);
        historia.setPaciente(null);

        log.info("Eliminada historia clínica id={} del paciente id={}", historia.getId(), pacienteId);
    }
}



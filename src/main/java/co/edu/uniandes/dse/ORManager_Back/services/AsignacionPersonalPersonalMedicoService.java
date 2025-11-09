package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionPersonalEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonalMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AsignacionPersonalRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PersonalMedicoRepository;
import jakarta.transaction.Transactional;

@Service
public class AsignacionPersonalPersonalMedicoService {

    @Autowired
    private AsignacionPersonalRepository asignacionPersonalRepository;

    @Autowired
    private PersonalMedicoRepository personalMedicoRepository;

    @Transactional
    public AsignacionPersonalEntity getAsignacionByPersonalMedico(Long personalMedicoId) throws EntityNotFoundException {
        PersonalMedicoEntity personalMedico = personalMedicoRepository.findById(personalMedicoId)
                .orElseThrow(() -> new EntityNotFoundException("Personal médico no encontrado"));
        return personalMedico.getAsignacionPersonal();
    }

    @Transactional
    public PersonalMedicoEntity getPersonalMedicoByAsignacion(Long asignacionId) throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionPersonalRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException("Asignación de personal no encontrada"));
        return asignacion.getPersonalMedico();
    }

    @Transactional
    public AsignacionPersonalEntity assignPersonalMedicoToAsignacion(Long personalMedicoId, Long asignacionId)
            throws EntityNotFoundException {
        PersonalMedicoEntity personalMedico = personalMedicoRepository.findById(personalMedicoId)
                .orElseThrow(() -> new EntityNotFoundException("Personal médico no encontrado"));
        AsignacionPersonalEntity asignacion = asignacionPersonalRepository.findById(asignacionId)
                .orElseThrow(() -> new EntityNotFoundException("Asignación de personal no encontrada"));

        personalMedico.setAsignacionPersonal(asignacion);
        asignacion.setPersonalMedico(personalMedico);

        personalMedicoRepository.save(personalMedico);
        return asignacionPersonalRepository.save(asignacion);
    }
}

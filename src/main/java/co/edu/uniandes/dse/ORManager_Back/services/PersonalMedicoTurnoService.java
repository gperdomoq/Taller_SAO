package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonalMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.PersonalMedicoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.TurnoRepository;
import jakarta.transaction.Transactional;

@Service
public class PersonalMedicoTurnoService {

    @Autowired
    private PersonalMedicoRepository personalMedicoRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Transactional
    public TurnoEntity getTurnoByPersonalMedico(Long personalMedicoId, Long turnoId) throws EntityNotFoundException {
        PersonalMedicoEntity personalMedico = personalMedicoRepository.findById(personalMedicoId)
                .orElseThrow(() -> new EntityNotFoundException("Personal médico no encontrado"));
        TurnoEntity turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new EntityNotFoundException("Turno no encontrado"));
        if (!turno.getPersonalMedico().getId().equals(personalMedico.getId())) {
            throw new EntityNotFoundException("El turno no pertenece al personal médico indicado");
        }
        return turno;
    }

    @Transactional
    public List<TurnoEntity> getTurnosByPersonalMedico(Long personalMedicoId) throws EntityNotFoundException {
        PersonalMedicoEntity personalMedico = personalMedicoRepository.findById(personalMedicoId)
                .orElseThrow(() -> new EntityNotFoundException("Personal médico no encontrado"));
        return personalMedico.getTurnos();
    }

    @Transactional
    public TurnoEntity addTurnoToPersonalMedico(Long personalMedicoId, Long turnoId) throws EntityNotFoundException {
        PersonalMedicoEntity personalMedico = personalMedicoRepository.findById(personalMedicoId)
                .orElseThrow(() -> new EntityNotFoundException("Personal médico no encontrado"));
        TurnoEntity turno = turnoRepository.findById(turnoId)
                .orElseThrow(() -> new EntityNotFoundException("Turno no encontrado"));

        turno.setPersonalMedico(personalMedico);
        return turnoRepository.save(turno);
    }

    @Transactional
    public void removeTurnoFromPersonalMedico(Long personalMedicoId, Long turnoId) throws EntityNotFoundException {
        TurnoEntity turno = getTurnoByPersonalMedico(personalMedicoId, turnoId);
        turnoRepository.delete(turno);
    }
}

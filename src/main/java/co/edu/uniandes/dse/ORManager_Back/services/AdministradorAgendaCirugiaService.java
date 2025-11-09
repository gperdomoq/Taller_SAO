package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.AdministradorEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.AgendaCirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AdministradorRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.AgendaCirugiaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AdministradorAgendaCirugiaService {

    @Autowired private AdministradorRepository administradorRepository;
    @Autowired private AgendaCirugiaRepository agendaRepository;

    /** Asocia una agenda existente a un administrador (1:1) */
    @Transactional
    public AgendaCirugiaEntity addAgendaToAdministrador(Long adminId, Long agendaId)
            throws EntityNotFoundException, IllegalOperationException {

        AdministradorEntity admin = administradorRepository.findById(adminId)
                .orElseThrow(() -> new EntityNotFoundException("Administrador no encontrado"));

        AgendaCirugiaEntity agenda = agendaRepository.findById(agendaId)
                .orElseThrow(() -> new EntityNotFoundException("Agenda no encontrada"));

        if (admin.getAgenda() != null && !admin.getAgenda().getId().equals(agenda.getId()))
            throw new IllegalOperationException("El administrador ya tiene una agenda asociada");

        // Mantener ambos lados
        admin.setAgenda(agenda);
        agenda.setAdministrador(admin);

        agendaRepository.save(agenda); // dueño de FK (si la FK está en Agenda)
        return agenda;
    }

    /** Obtiene la agenda de un administrador */
    @Transactional
    public AgendaCirugiaEntity getAgendaByAdministrador(Long adminId) throws EntityNotFoundException {
        AdministradorEntity admin = administradorRepository.findById(adminId)
                .orElseThrow(() -> new EntityNotFoundException("Administrador no encontrado"));
        if (admin.getAgenda() == null) throw new EntityNotFoundException("El administrador no tiene agenda");
        return admin.getAgenda();
    }

    /** Reemplaza la agenda de un administrador por otra */
    @Transactional
    public AgendaCirugiaEntity replaceAgenda(Long adminId, Long nuevaAgendaId)
            throws EntityNotFoundException {

        AdministradorEntity admin = administradorRepository.findById(adminId)
                .orElseThrow(() -> new EntityNotFoundException("Administrador no encontrado"));

        AgendaCirugiaEntity nueva = agendaRepository.findById(nuevaAgendaId)
                .orElseThrow(() -> new EntityNotFoundException("Agenda no encontrada"));

        // Desvincular la anterior (si existe)
        if (admin.getAgenda() != null) {
            AgendaCirugiaEntity anterior = admin.getAgenda();
            anterior.setAdministrador(null);
            agendaRepository.save(anterior);
        }

        admin.setAgenda(nueva);
        nueva.setAdministrador(admin);
        agendaRepository.save(nueva);
        return nueva;
    }

    /** Desasocia la agenda de un administrador (si tu regla lo permite) */
    @Transactional
    public void removeAgendaFromAdministrador(Long adminId) throws EntityNotFoundException {
        AdministradorEntity admin = administradorRepository.findById(adminId)
                .orElseThrow(() -> new EntityNotFoundException("Administrador no encontrado"));

        AgendaCirugiaEntity agenda = admin.getAgenda();
        if (agenda == null) throw new EntityNotFoundException("El administrador no tiene agenda");

        admin.setAgenda(null);
        agenda.setAdministrador(null);
        agendaRepository.save(agenda);
    }
}


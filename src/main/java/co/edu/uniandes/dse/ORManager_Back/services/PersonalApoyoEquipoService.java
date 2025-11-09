package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonalApoyoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.EquipoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PersonalApoyoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PersonalApoyoEquipoService {

    @Autowired
    private PersonalApoyoRepository personalRepository;

    @Autowired
    private EquipoRepository equipoRepository;

    private static final String NO_EQUIPO = "Equipo no encontrado";
    private static final String NO_PERSONAL = "Personal de apoyo no encontrado";

    @Transactional
    public PersonalApoyoEntity asignarEquipoAPersonal(Long personalId, Long equipoId)
            throws EntityNotFoundException {
        log.info("Asignando equipo {} al personal {}", equipoId, personalId);

        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL));

        EquipoEntity equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_EQUIPO));

        if (!personal.getEquipos().contains(equipo)) {
            personal.getEquipos().add(equipo);
        }

        if (!equipo.getPersonalApoyo().contains(personal)) {
            equipo.getPersonalApoyo().add(personal);
        }

        return personalRepository.save(personal);
    }

    @Transactional
    public void removerEquipoDePersonal(Long personalId, Long equipoId)
            throws EntityNotFoundException {
        log.info("Removiendo equipo {} del personal {}", equipoId, personalId);

        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL));

        EquipoEntity equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_EQUIPO));

        personal.getEquipos().remove(equipo);
        equipo.getPersonalApoyo().remove(personal);

        personalRepository.save(personal);
    }

    @Transactional
    public List<EquipoEntity> getEquiposDePersonal(Long personalId) throws EntityNotFoundException {
        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL));
        return personal.getEquipos();
    }

    @Transactional
    public List<PersonalApoyoEntity> getPersonalDeEquipo(Long equipoId) throws EntityNotFoundException {
        EquipoEntity equipo = equipoRepository.findById(equipoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_EQUIPO));
        return equipo.getPersonalApoyo();
    }
}

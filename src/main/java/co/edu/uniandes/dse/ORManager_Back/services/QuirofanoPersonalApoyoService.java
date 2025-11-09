package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonalApoyoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.PersonalApoyoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.QuirofanoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class QuirofanoPersonalApoyoService {

    @Autowired
    private QuirofanoRepository quirofanoRepository;

    @Autowired
    private PersonalApoyoRepository personalRepository;


    private static final String NO_QUIROFANO = "Quirófano no encontrado";
    private static final String NO_PERSONAL = "Personal de apoyo no encontrado";

    @Transactional
    public QuirofanoEntity asignarPersonal(Long quirofanoId, Long personalId)
            throws EntityNotFoundException {
        log.info("Asignando personal {} al quirófano {}", personalId, quirofanoId);

        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_QUIROFANO));

        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL));

        if (!quirofano.getPersonalApoyo().contains(personal)) {
            quirofano.getPersonalApoyo().add(personal);
        }

        if (!personal.getQuirofanos().contains(quirofano)) {
            personal.getQuirofanos().add(quirofano);
        }

        return quirofanoRepository.save(quirofano);
    }

    @Transactional
    public void removerPersonal(Long quirofanoId, Long personalId)
            throws EntityNotFoundException {
        log.info("Removiendo personal {} del quirófano {}", personalId, quirofanoId);

        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_QUIROFANO));

        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL));

        quirofano.getPersonalApoyo().remove(personal);
        personal.getQuirofanos().remove(quirofano);

        quirofanoRepository.save(quirofano);
    }

    @Transactional
    public List<PersonalApoyoEntity> getPersonalDeQuirofano(Long quirofanoId)
            throws EntityNotFoundException {
        log.info("Consultando personal de quirófano {}", quirofanoId);

        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_QUIROFANO));

        return quirofano.getPersonalApoyo();
    }

    @Transactional
    public List<PersonalApoyoEntity> reemplazarPersonal(Long quirofanoId, List<Long> nuevosIds)
            throws EntityNotFoundException {

        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_QUIROFANO));

        for (PersonalApoyoEntity personal : quirofano.getPersonalApoyo()) {
            personal.getQuirofanos().remove(quirofano);
        }

        List<PersonalApoyoEntity> validados = new ArrayList<>();
        for (Long id : nuevosIds) {
            PersonalApoyoEntity encontrado = personalRepository.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL + " con id " + id));
            validados.add(encontrado);
        }

        quirofano.getPersonalApoyo().clear();

        for (PersonalApoyoEntity personal : validados) {
            quirofano.getPersonalApoyo().add(personal);
            personal.getQuirofanos().add(quirofano);
        }

        quirofanoRepository.save(quirofano);
        return validados;
    }

    @Transactional
    public PersonalApoyoEntity agregarPersonal(Long quirofanoId, Long personalId) throws EntityNotFoundException {
        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException("Quirofano no encontrado"));
        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException("Personal de apoyo no encontrado"));

        if (!quirofano.getPersonalApoyo().contains(personal)) {
            quirofano.getPersonalApoyo().add(personal);
        }
        if (!personal.getQuirofanos().contains(quirofano)) {
            personal.getQuirofanos().add(quirofano);
        }

        quirofanoRepository.save(quirofano);
        personalRepository.save(personal);

        return personal;
    }

    @Transactional
    public List<PersonalApoyoEntity> obtenerPersonal(Long quirofanoId) throws EntityNotFoundException {
        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException("Quirofano no encontrado"));

        quirofano.getPersonalApoyo().size();

        return quirofano.getPersonalApoyo();
    }

    @Transactional
    public PersonalApoyoEntity obtenerPersonal(Long quirofanoId, Long personalId) throws EntityNotFoundException, IllegalOperationException {
        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException("Quirofano no encontrado"));

        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException("Personal de apoyo no encontrado"));

        if (!quirofano.getPersonalApoyo().contains(personal)) {
            throw new IllegalOperationException("El personal de apoyo no está asignado a este quirófano");
        }

        return personal;
    }

    @Transactional
    public void eliminarPersonal(Long quirofanoId, Long personalId) throws EntityNotFoundException {
        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException("Quirofano no encontrado"));
        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException("Personal de apoyo no encontrado"));

        quirofano.getPersonalApoyo().remove(personal);
    }

}

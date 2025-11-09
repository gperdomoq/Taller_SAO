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
public class PersonalApoyoQuirofanoService {

    @Autowired
    private PersonalApoyoRepository personalRepository;

    @Autowired
    private QuirofanoRepository quirofanoRepository;

    private static final String NO_PERSONAL = "Personal de apoyo no encontrado";
    private static final String NO_QUIROFANO = "Quirófano no encontrado";

    @Transactional
    public PersonalApoyoEntity asignarPersonalAQuirofano(Long personalId, Long quirofanoId)
            throws EntityNotFoundException {
        log.info("Asignando personal {} al quirófano {}", personalId, quirofanoId);

        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL));

        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_QUIROFANO));

        if (!personal.getQuirofanos().contains(quirofano)) {
            personal.getQuirofanos().add(quirofano);
        }

        if (!quirofano.getPersonalApoyo().contains(personal)) {
            quirofano.getPersonalApoyo().add(personal);
        }

        return personalRepository.save(personal);
    }

    @Transactional
    public void removerPersonalDeQuirofano(Long personalId, Long quirofanoId)
            throws EntityNotFoundException {
        log.info("Removiendo quirófano {} del personal {}", quirofanoId, personalId);

        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL));

        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_QUIROFANO));

        personal.getQuirofanos().remove(quirofano);
        quirofano.getPersonalApoyo().remove(personal);

        personalRepository.save(personal);
    }

    @Transactional
    public List<QuirofanoEntity> getQuirofanosDePersonal(Long personalId) throws EntityNotFoundException {
        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException(NO_PERSONAL));
        return personal.getQuirofanos();
    }

    @Transactional
    public List<PersonalApoyoEntity> getPersonalDeQuirofano(Long quirofanoId) throws EntityNotFoundException {
        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException(NO_QUIROFANO));
        return quirofano.getPersonalApoyo();
    }

    @Transactional
    public QuirofanoEntity agregarQuirofano(Long personalId, Long quirofanoId) throws EntityNotFoundException {
        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException("Personal de apoyo no encontrado"));
        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException("Quirofano no encontrado"));

        personal.getQuirofanos().add(quirofano);
        return quirofano;
    }

    @Transactional
    public List<QuirofanoEntity> obtenerQuirofanos(Long personalId) throws EntityNotFoundException {
        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException("Personal de apoyo no encontrado"));

        return personal.getQuirofanos();
    }

    @Transactional
    public QuirofanoEntity obtenerQuirofano(Long personalId, Long quirofanoId) throws EntityNotFoundException, IllegalOperationException {
        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException("Personal de apoyo no encontrado"));

        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException("Quirofano no encontrado"));

        if (!personal.getQuirofanos().contains(quirofano)) {
            throw new IllegalOperationException("El quirófano no está asignado a este personal de apoyo");
        }

        return quirofano;
    }

    @Transactional
    public List<QuirofanoEntity> reemplazarQuirofanos(Long personalId, List<QuirofanoEntity> nuevosQuirofanos)
            throws EntityNotFoundException {

        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException("Personal de apoyo no encontrado"));

        List<QuirofanoEntity> validados = new ArrayList<>();
        for (QuirofanoEntity q : nuevosQuirofanos) {
            QuirofanoEntity encontrado = quirofanoRepository.findById(q.getId())
                    .orElseThrow(() -> new EntityNotFoundException("Quirofano no encontrado con id " + q.getId()));
            validados.add(encontrado);
        }

        personal.setQuirofanos(validados);
        return personal.getQuirofanos();
    }

    @Transactional
    public void eliminarQuirofano(Long personalId, Long quirofanoId) throws EntityNotFoundException {
        PersonalApoyoEntity personal = personalRepository.findById(personalId)
                .orElseThrow(() -> new EntityNotFoundException("Personal de apoyo no encontrado"));
        QuirofanoEntity quirofano = quirofanoRepository.findById(quirofanoId)
                .orElseThrow(() -> new EntityNotFoundException("Quirofano no encontrado"));

        personal.getQuirofanos().remove(quirofano);
    }
}

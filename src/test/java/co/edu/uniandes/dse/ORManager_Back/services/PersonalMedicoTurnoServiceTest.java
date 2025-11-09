package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonalMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Import(PersonalMedicoTurnoService.class)
public class PersonalMedicoTurnoServiceTest {

    @Autowired
    private PersonalMedicoTurnoService personalMedicoTurnoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private PersonalMedicoEntity personalMedico;
    private TurnoEntity turno;

    @BeforeEach
    void setUp() {

        personalMedico = factory.manufacturePojo(EnfermeraEntity.class);

        if (personalMedico.getEspecialidad() == null || personalMedico.getEspecialidad().isBlank()) {
            personalMedico.setEspecialidad("Especialidad Test");
        }
        personalMedico.setDisponible(true);
        entityManager.persist(personalMedico);

        turno = factory.manufacturePojo(TurnoEntity.class);

        turno.setInicioTurno(LocalDateTime.of(2025, 9, 7, 8, 0)); 
        turno.setFinTurno(LocalDateTime.of(2025, 9, 7, 16, 0));   
        turno.setPersonalMedico(personalMedico);
        entityManager.persist(turno);

        personalMedico.getTurnos().add(turno);
        entityManager.merge(personalMedico);
    }

    @Test
    void testGetTurnosByPersonalMedico() throws EntityNotFoundException {
        List<TurnoEntity> result = personalMedicoTurnoService.getTurnosByPersonalMedico(personalMedico.getId());
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(turno.getId(), result.get(0).getId());
    }

    @Test
    void testAddTurnoToPersonalMedico() throws EntityNotFoundException {
        TurnoEntity newTurno = factory.manufacturePojo(TurnoEntity.class);
        entityManager.persist(newTurno);

        TurnoEntity result = personalMedicoTurnoService.addTurnoToPersonalMedico(personalMedico.getId(), newTurno.getId());
        assertNotNull(result);
        assertEquals(personalMedico.getId(), result.getPersonalMedico().getId());
    }

    @Test
    void testGetTurnosByInvalidPersonalMedico() {
        assertThrows(EntityNotFoundException.class, () -> {
            personalMedicoTurnoService.getTurnosByPersonalMedico(999L);
        });
    }

    @Test
    void testAddTurnoToInvalidPersonalMedico() {
        assertThrows(EntityNotFoundException.class, () -> {
            personalMedicoTurnoService.addTurnoToPersonalMedico(999L, turno.getId());
        });
    }
}

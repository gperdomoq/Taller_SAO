package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonalMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Import(PersonalMedicoService.class)
public class PersonalMedicoServiceTest {

    @Autowired
    private PersonalMedicoService personalMedicoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private PersonalMedicoEntity personalMedico;

    @BeforeEach
    void setUp() {
        personalMedico = factory.manufacturePojo(EnfermeraEntity.class);

        if (personalMedico.getNombre() == null || personalMedico.getNombre().isBlank()) {
            personalMedico.setNombre("Personal Médico Test");
        }
        entityManager.persist(personalMedico);
    }

    @Test
    void testCreatePersonalMedico() throws IllegalOperationException {
        PersonalMedicoEntity newPersonalMedico = factory.manufacturePojo(EnfermeraEntity.class);
        newPersonalMedico.setNombre("Nuevo Personal Médico");
        PersonalMedicoEntity result = personalMedicoService.createPersonalMedico(newPersonalMedico);

        assertNotNull(result);
        assertEquals(newPersonalMedico.getNombre(), result.getNombre());
    }

    @Test
    void testCreatePersonalMedicoWithNullName() {
        PersonalMedicoEntity newPersonalMedico = factory.manufacturePojo(EnfermeraEntity.class);
        newPersonalMedico.setNombre(null);

        assertThrows(IllegalOperationException.class, () -> {
            personalMedicoService.createPersonalMedico(newPersonalMedico);
        });
    }

    @Test
    void testGetPersonalMedico() {
        List<PersonalMedicoEntity> personalMedicoList = personalMedicoService.getPersonalMedico();
        assertNotNull(personalMedicoList);
        assertEquals(1, personalMedicoList.size());
    }

    @Test
    void testGetPersonalMedicoById() throws EntityNotFoundException {
        PersonalMedicoEntity result = personalMedicoService.getPersonalMedico(personalMedico.getId());
        assertNotNull(result);
        assertEquals(personalMedico.getNombre(), result.getNombre());
    }

    @Test
    void testGetPersonalMedicoByInvalidId() {
        assertThrows(EntityNotFoundException.class, () -> {
            personalMedicoService.getPersonalMedico(999L);
        });
    }

    @Test
    void testUpdatePersonalMedico() throws EntityNotFoundException, IllegalOperationException {

        PersonalMedicoEntity updatedPersonalMedico = factory.manufacturePojo(EnfermeraEntity.class);
        updatedPersonalMedico.setNombre("Personal Médico Actualizado");

        PersonalMedicoEntity result = personalMedicoService.updatePersonalMedico(personalMedico.getId(), updatedPersonalMedico);

        assertNotNull(result);
        assertEquals("Personal Médico Actualizado", result.getNombre());
    }

    @Test
    void testDeletePersonalMedico() throws EntityNotFoundException {
        personalMedicoService.deletePersonalMedico(personalMedico.getId());
        assertThrows(EntityNotFoundException.class, () -> {
            personalMedicoService.getPersonalMedico(personalMedico.getId());
        });
    }
}

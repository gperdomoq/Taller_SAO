package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionPersonalEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonalMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Import(AsignacionPersonalPersonalMedicoService.class)
public class AsignacionPersonalPersonalMedicoServiceTest {

    @Autowired
    private AsignacionPersonalPersonalMedicoService asignacionPersonalPersonalMedicoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private PersonalMedicoEntity personalMedico;
    private AsignacionPersonalEntity asignacionPersonal;

    @BeforeEach
    void setUp() {
        personalMedico = factory.manufacturePojo(EnfermeraEntity.class);
        entityManager.persist(personalMedico);

        asignacionPersonal = factory.manufacturePojo(AsignacionPersonalEntity.class);
        asignacionPersonal.setPersonalMedico(personalMedico);
        personalMedico.setAsignacionPersonal(asignacionPersonal);
        entityManager.persist(asignacionPersonal);
        entityManager.merge(personalMedico);
    }

    @Test
    void testGetAsignacionByPersonalMedico() throws EntityNotFoundException {
        AsignacionPersonalEntity result = asignacionPersonalPersonalMedicoService.getAsignacionByPersonalMedico(personalMedico.getId());
        assertNotNull(result);
        assertEquals(asignacionPersonal.getId(), result.getId());
    }

    @Test
    void testGetPersonalMedicoByAsignacion() throws EntityNotFoundException {
        PersonalMedicoEntity result = asignacionPersonalPersonalMedicoService.getPersonalMedicoByAsignacion(asignacionPersonal.getId());
        assertNotNull(result);
        assertEquals(personalMedico.getId(), result.getId());
    }

    @Test
    void testAssignPersonalMedicoToAsignacion() throws EntityNotFoundException {
        AsignacionPersonalEntity newAsignacion = factory.manufacturePojo(AsignacionPersonalEntity.class);
        entityManager.persist(newAsignacion);

        AsignacionPersonalEntity result = asignacionPersonalPersonalMedicoService.assignPersonalMedicoToAsignacion(personalMedico.getId(),
                newAsignacion.getId());
        assertNotNull(result);
        assertEquals(personalMedico.getId(), result.getPersonalMedico().getId());
    }

    @Test
    void testGetAsignacionByInvalidPersonalMedico() {
        assertThrows(EntityNotFoundException.class, () -> {
            asignacionPersonalPersonalMedicoService.getAsignacionByPersonalMedico(999L);
        });
    }

    @Test
    void testGetPersonalMedicoByInvalidAsignacion() {
        assertThrows(EntityNotFoundException.class, () -> {
            asignacionPersonalPersonalMedicoService.getPersonalMedicoByAsignacion(999L);
        });
    }
}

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

import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Import(EnfermeraService.class)
public class EnfermeraServiceTest {

    @Autowired
    private EnfermeraService enfermeraService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private EnfermeraEntity enfermera;

    @BeforeEach
    void setUp() {
        enfermera = factory.manufacturePojo(EnfermeraEntity.class);
        enfermera.setNombre("Enfermera Test");
        entityManager.persist(enfermera);
    }

    @Test
    void testCreateEnfermera() throws IllegalOperationException {
        EnfermeraEntity newEnfermera = factory.manufacturePojo(EnfermeraEntity.class);
        newEnfermera.setNombre("Nueva Enfermera");
        EnfermeraEntity result = enfermeraService.createEnfermera(newEnfermera);

        assertNotNull(result);
        assertEquals(newEnfermera.getNombre(), result.getNombre());
    }

    @Test
    void testCreateEnfermeraWithNullName() {
        EnfermeraEntity newEnfermera = factory.manufacturePojo(EnfermeraEntity.class);
        newEnfermera.setNombre(null);

        assertThrows(IllegalOperationException.class, () -> {
            enfermeraService.createEnfermera(newEnfermera);
        });
    }

    @Test
    void testGetEnfermeras() {
        List<EnfermeraEntity> enfermeras = enfermeraService.getEnfermeras();
        assertNotNull(enfermeras);
        assertEquals(1, enfermeras.size());
    }

    @Test
    void testGetEnfermeraById() throws EntityNotFoundException {
        EnfermeraEntity result = enfermeraService.getEnfermera(enfermera.getId());
        assertNotNull(result);
        assertEquals(enfermera.getNombre(), result.getNombre());
    }

    @Test
    void testGetEnfermeraByInvalidId() {
        assertThrows(EntityNotFoundException.class, () -> {
            enfermeraService.getEnfermera(999L);
        });
    }

    @Test
    void testUpdateEnfermera() throws EntityNotFoundException, IllegalOperationException {
        EnfermeraEntity updatedEnfermera = factory.manufacturePojo(EnfermeraEntity.class);
        updatedEnfermera.setNombre("Enfermera Actualizada");

        EnfermeraEntity result = enfermeraService.updateEnfermera(enfermera.getId(), updatedEnfermera);

        assertNotNull(result);
        assertEquals("Enfermera Actualizada", result.getNombre());
    }

    @Test
    void testDeleteEnfermera() throws EntityNotFoundException {
        enfermeraService.deleteEnfermera(enfermera.getId());
        assertThrows(EntityNotFoundException.class, () -> {
            enfermeraService.getEnfermera(enfermera.getId());
        });
    }
}

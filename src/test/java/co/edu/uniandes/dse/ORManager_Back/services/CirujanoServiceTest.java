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

import co.edu.uniandes.dse.ORManager_Back.entities.CirujanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(CirujanoService.class)
public class CirujanoServiceTest {

    @Autowired
    private CirujanoService cirujanoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private CirujanoEntity cirujano;

    @BeforeEach
    void setUp() {
        cirujano = factory.manufacturePojo(CirujanoEntity.class);
        cirujano.setNombre("Cirujano Test");
        entityManager.persist(cirujano);
    }

    @Test
    void testCreateCirujano() throws IllegalOperationException {
        CirujanoEntity newCirujano = factory.manufacturePojo(CirujanoEntity.class);
        newCirujano.setNombre("Nuevo Cirujano");
        CirujanoEntity result = cirujanoService.createCirujano(newCirujano);

        assertNotNull(result);
        assertEquals(newCirujano.getNombre(), result.getNombre());
    }

    @Test
    void testCreateCirujanoWithNullName() {
        CirujanoEntity newCirujano = factory.manufacturePojo(CirujanoEntity.class);
        newCirujano.setNombre(null);

        assertThrows(IllegalOperationException.class, () -> {
            cirujanoService.createCirujano(newCirujano);
        });
    }

    @Test
    void testGetCirujanos() {
        List<CirujanoEntity> cirujanos = cirujanoService.getCirujanos();
        assertNotNull(cirujanos);
        assertEquals(1, cirujanos.size());
    }

    @Test
    void testGetCirujanoById() throws EntityNotFoundException {
        CirujanoEntity result = cirujanoService.getCirujano(cirujano.getId());
        assertNotNull(result);
        assertEquals(cirujano.getNombre(), result.getNombre());
    }

    @Test
    void testGetCirujanoByInvalidId() {
        assertThrows(EntityNotFoundException.class, () -> {
            cirujanoService.getCirujano(999L);
        });
    }

    @Test
    void testUpdateCirujano() throws EntityNotFoundException, IllegalOperationException {
        CirujanoEntity updatedCirujano = factory.manufacturePojo(CirujanoEntity.class);
        updatedCirujano.setNombre("Cirujano Actualizado");

        CirujanoEntity result = cirujanoService.updateCirujano(cirujano.getId(), updatedCirujano);

        assertNotNull(result);
        assertEquals("Cirujano Actualizado", result.getNombre());
    }

    @Test
    void testDeleteCirujano() throws EntityNotFoundException {
        cirujanoService.deleteCirujano(cirujano.getId());
        assertThrows(EntityNotFoundException.class, () -> {
            cirujanoService.getCirujano(cirujano.getId());
        });
    }
}

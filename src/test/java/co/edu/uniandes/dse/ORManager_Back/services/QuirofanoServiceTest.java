package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;


@DataJpaTest
@Transactional
@Import(QuirofanoService.class)
class QuirofanoServiceTest {

    @Autowired
    private QuirofanoService quirofanoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<QuirofanoEntity> quirofanoList = new ArrayList<>();

    /**
     * Configuración inicial de la prueba.
     */
    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    /**
     * Limpia las tablas que están implicadas en la prueba.
     */
    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from QuirofanoEntity").executeUpdate();
    }

    /**
     * Inserta los datos iniciales para el correcto funcionamiento de las pruebas.
     */
    private void insertData() {
        for (int i = 0; i < 3; i++) {
            QuirofanoEntity entity = factory.manufacturePojo(QuirofanoEntity.class);
            entityManager.persist(entity);
            quirofanoList.add(entity);
        }
    }

    /**
     * Prueba para crear un Quirofano.
     */
    @Test
    void testCreateQuirofano() throws IllegalOperationException {
        QuirofanoEntity newEntity = factory.manufacturePojo(QuirofanoEntity.class);
        newEntity.setNombre("Qx-01");
        QuirofanoEntity result = quirofanoService.createQuirofano(newEntity);

        assertNotNull(result);
        QuirofanoEntity entity = entityManager.find(QuirofanoEntity.class, result.getId());
        assertEquals(newEntity.getId(), entity.getId());
        assertTrue(entity.getNombre().startsWith("Qx-"));
        assertEquals(newEntity.getTipo(), entity.getTipo());
        assertEquals(newEntity.getEstado(), entity.getEstado());
    }

    /**
     * Prueba para crear un Quirofano con nombre default.
     */
    @Test
    void testCreateQuirofanoIgnoresInputName() throws IllegalOperationException {
        QuirofanoEntity newEntity = factory.manufacturePojo(QuirofanoEntity.class);
        newEntity.setNombre("NombreManual");

        assertThrows(IllegalOperationException.class, () -> {
        quirofanoService.createQuirofano(newEntity);
        });
    }

    @Test
    void testCreateQuirofanoDuplicado() throws IllegalOperationException {
        QuirofanoEntity entity1 = factory.manufacturePojo(QuirofanoEntity.class);
        entity1.setNombre("Qx-01");
        quirofanoService.createQuirofano(entity1);

        QuirofanoEntity entity2 = factory.manufacturePojo(QuirofanoEntity.class);
        entity2.setNombre("Qx-01"); // mismo nombre

        assertThrows(IllegalOperationException.class, () -> {
            quirofanoService.createQuirofano(entity2);
        });
    }


    /**
     * Prueba para consultar la lista de Quirofanos.
     */
    @Test
    void testGetQuirofanos() {
        List<QuirofanoEntity> list = quirofanoService.getQuirofanos();
        assertEquals(quirofanoList.size(), list.size());

        for (QuirofanoEntity entity : list) {
            boolean found = false;
            for (QuirofanoEntity storedEntity : quirofanoList) {
                if (entity.getId().equals(storedEntity.getId())) {
                    found = true;
                }
            }
            assertTrue(found);
        }
    }

    /**
     * Prueba para consultar un Quirofano existente.
     */
    @Test
    void testGetQuirofano() throws EntityNotFoundException {
        QuirofanoEntity entity = quirofanoList.get(0);
        QuirofanoEntity resultEntity = quirofanoService.getQuirofano(entity.getId());
        assertNotNull(resultEntity);
        assertEquals(entity.getId(), resultEntity.getId());
        assertEquals(entity.getNombre(), resultEntity.getNombre());
    }

    /**
     * Prueba para consultar un Quirofano inexistente.
     */
    @Test
    void testGetInvalidQuirofano() {
        assertThrows(EntityNotFoundException.class, () -> {
            quirofanoService.getQuirofano(0L);
        });
    }

    /**
     * Prueba para actualizar un Quirofano.
     */
    @Test
    void testUpdateQuirofano() throws EntityNotFoundException, IllegalOperationException {
        QuirofanoEntity entity = quirofanoList.get(0);
        QuirofanoEntity pojoEntity = factory.manufacturePojo(QuirofanoEntity.class);

        quirofanoService.updateQuirofano(entity.getId(), pojoEntity);

        QuirofanoEntity resp = entityManager.find(QuirofanoEntity.class, entity.getId());

        assertEquals(pojoEntity.getId(), resp.getId());
        assertEquals(entity.getNombre(), resp.getNombre());
        assertEquals(pojoEntity.getTipo(), resp.getTipo());
        assertEquals(pojoEntity.getEstado(), resp.getEstado());
    }

    /**
     * Prueba para actualizar un Quirofano inexistente.
     */
    @Test
    void testUpdateInvalidQuirofano() {
        assertThrows(EntityNotFoundException.class, () -> {
            QuirofanoEntity pojoEntity = factory.manufacturePojo(QuirofanoEntity.class);
            pojoEntity.setNombre("Invalid");
            quirofanoService.updateQuirofano(0L, pojoEntity);
        });
    }

    /**
     * Prueba para eliminar un Quirofano existente.
     */
    @Test
    void testDeleteQuirofano() throws EntityNotFoundException {
        QuirofanoEntity entity = quirofanoList.get(0);
        quirofanoService.deleteQuirofano(entity.getId());
        QuirofanoEntity deleted = entityManager.find(QuirofanoEntity.class, entity.getId());
        assertNull(deleted);
    }

    /**
     * Prueba para eliminar un Quirofano inexistente.
     */
    @Test
    void testDeleteInvalidQuirofano() {
        assertThrows(EntityNotFoundException.class, () -> {
            quirofanoService.deleteQuirofano(0L);
        });
    }
}

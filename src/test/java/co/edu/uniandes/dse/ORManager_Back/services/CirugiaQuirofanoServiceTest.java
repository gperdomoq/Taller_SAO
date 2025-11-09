
package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(CirugiaQuirofanoService.class)
public class CirugiaQuirofanoServiceTest {

    @Autowired
    private CirugiaQuirofanoService service;

    @Autowired
    private TestEntityManager entityManager;

    private final PodamFactory factory = new PodamFactoryImpl();

    private CirugiaEntity c0, c1, c2;
    private QuirofanoEntity q0, q1, q2;

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("DELETE FROM QuirofanoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM CirugiaEntity").executeUpdate();
    }

    private void insertData() {
        c0 = factory.manufacturePojo(CirugiaEntity.class);
        c0.setId(null);
        c0.setQuirofano(null);
        entityManager.persist(c0);

        c1 = factory.manufacturePojo(CirugiaEntity.class);
        c1.setId(null);
        c1.setQuirofano(null);
        entityManager.persist(c1);

        c2 = factory.manufacturePojo(CirugiaEntity.class);
        c2.setId(null);
        c2.setQuirofano(null);
        entityManager.persist(c2);

        
        q0 = factory.manufacturePojo(QuirofanoEntity.class);
        q0.setId(null);
        q0.setCirugias(new ArrayList<>());
        entityManager.persist(q0);

        q1 = factory.manufacturePojo(QuirofanoEntity.class);
        q1.setId(null);
        q1.setCirugias(new ArrayList<>());
        entityManager.persist(q1);

        q2 = factory.manufacturePojo(QuirofanoEntity.class);
        q2.setId(null);
        q2.setCirugias(new ArrayList<>());
        entityManager.persist(q2);

        
        c0.setQuirofano(q0);
        q0.getCirugias().add(c0);
        entityManager.persist(c0);
        entityManager.persist(q0);

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testAddQuirofano() throws EntityNotFoundException {
        QuirofanoEntity result = service.addQuirofano(c1.getId(), q1.getId());
        assertNotNull(result);
        assertEquals(q1.getId(), result.getId());

        CirugiaEntity updated = entityManager.find(CirugiaEntity.class, c1.getId());
        assertNotNull(updated.getQuirofano());
        assertEquals(q1.getId(), updated.getQuirofano().getId());
    }

    @Test
    void testAddQuirofano_CirugiaNoExiste() {
        assertThrows(EntityNotFoundException.class, () -> service.addQuirofano(999L, q1.getId()));
    }

    @Test
    void testAddQuirofano_QuirofanoNoExiste() {
        assertThrows(EntityNotFoundException.class, () -> service.addQuirofano(c1.getId(), 999L));
    }

    @Test
    void testGetQuirofano() throws EntityNotFoundException {
        QuirofanoEntity result = service.getQuirofano(c0.getId());
        assertNotNull(result);
        assertEquals(q0.getId(), result.getId());
    }

    @Test
    void testGetQuirofano_CirugiaNoExiste() {
        assertThrows(EntityNotFoundException.class, () -> service.getQuirofano(999L));
    }

    @Test
    void testGetQuirofano_SinAsociacion() {
        assertThrows(EntityNotFoundException.class, () -> service.getQuirofano(c2.getId()));
    }

    @Test
    void testReplaceQuirofano() throws EntityNotFoundException {
        QuirofanoEntity result = service.replaceQuirofano(c0.getId(), q2.getId());
        assertNotNull(result);
        assertEquals(q2.getId(), result.getId());

        CirugiaEntity updated = entityManager.find(CirugiaEntity.class, c0.getId());
        assertNotNull(updated.getQuirofano());
        assertEquals(q2.getId(), updated.getQuirofano().getId());
    }

    @Test
    void testReplaceQuirofano_CirugiaNoExiste() {
        assertThrows(EntityNotFoundException.class, () -> service.replaceQuirofano(999L, q2.getId()));
    }

    @Test
    void testReplaceQuirofano_QuirofanoNoExiste() {
        assertThrows(EntityNotFoundException.class, () -> service.replaceQuirofano(c0.getId(), 999L));
    }

   
    @Test
    void testRemoveQuirofano() throws EntityNotFoundException {
        service.removeQuirofano(c0.getId());

        CirugiaEntity cirugia = entityManager.find(CirugiaEntity.class, c0.getId());
        assertNotNull(cirugia);
        org.junit.jupiter.api.Assertions.assertEquals(null, cirugia.getQuirofano());

        QuirofanoEntity quirofano = entityManager.find(QuirofanoEntity.class, q0.getId());
        // El quirófano ya no contiene la cirugía
        org.junit.jupiter.api.Assertions.assertEquals(false, quirofano.getCirugias().stream()
                .anyMatch(c -> c.getId().equals(c0.getId())));
    }

    @Test
    void testRemoveQuirofano_CirugiaNoExiste() {
        assertThrows(EntityNotFoundException.class, () -> service.removeQuirofano(999L));
    }

    @Test
    void testRemoveQuirofano_SinAsociacion() {
        assertThrows(EntityNotFoundException.class, () -> service.removeQuirofano(c1.getId()));
    }
}


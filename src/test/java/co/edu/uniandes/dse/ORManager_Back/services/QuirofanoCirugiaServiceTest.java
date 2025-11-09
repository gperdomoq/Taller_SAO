package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;


import java.util.ArrayList;
import java.util.List;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(QuirofanoCirugiaService.class)  
public class QuirofanoCirugiaServiceTest {

    @Autowired
    private QuirofanoCirugiaService service;

    @Autowired
    private TestEntityManager entityManager;

    private final PodamFactory factory = new PodamFactoryImpl();

    private final List<QuirofanoEntity> quirofanoList = new ArrayList<>();
    private final List<CirugiaEntity> cirugiaList = new ArrayList<>();
    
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
        // Cirugías
        for (int i = 0; i < 3; i++) {
            CirugiaEntity c = factory.manufacturePojo(CirugiaEntity.class);
            c.setId(null);
            c.setQuirofano(null);
            entityManager.persist(c);
            cirugiaList.add(c);
        }

        // Quirófanos
        for (int i = 0; i < 3; i++) {
            QuirofanoEntity q = factory.manufacturePojo(QuirofanoEntity.class);
            q.setId(null);
            q.setCirugias(new ArrayList<>());
            entityManager.persist(q);
            quirofanoList.add(q);
        }

        QuirofanoEntity q0 = quirofanoList.get(0);
        CirugiaEntity c0 = cirugiaList.get(0);
        c0.setQuirofano(q0);
        q0.getCirugias().add(c0);
        entityManager.persist(q0);
        entityManager.persist(c0);
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testAddCirugia() throws EntityNotFoundException {
        QuirofanoEntity quirofano = quirofanoList.get(0);
        CirugiaEntity cirugia = cirugiaList.get(0);

        CirugiaEntity result = service.addCirugia(quirofano.getId(), cirugia.getId());
        assertNotNull(result);
        assertEquals(cirugia.getId(), result.getId());

        QuirofanoEntity updated = entityManager.find(QuirofanoEntity.class, quirofano.getId());
        assertNotNull(updated.getCirugias());
        assertEquals(cirugia.getId(), updated.getCirugias().get(0).getId());
    }

    @Test
    void testAddCirugia_QuirofanoNoExiste() {
        CirugiaEntity cirugia = cirugiaList.get(0);
        assertThrows(EntityNotFoundException.class, () -> service.addCirugia(999L, cirugia.getId()));
        
    }

    @Test
    void testAddCirugia_CirugiaNoExiste() {
        QuirofanoEntity quirofano = quirofanoList.get(0);
        assertThrows(EntityNotFoundException.class, () -> service.addCirugia(quirofano.getId(), 999L));
    }

    @Test
    void testGetCirugia() throws EntityNotFoundException {
        QuirofanoEntity quirofano = quirofanoList.get(0);
        CirugiaEntity cirugia = quirofano.getCirugias().get(0);

        CirugiaEntity result = service.getCirugia(quirofano.getId(), cirugia.getId());
        assertNotNull(result);
        assertEquals(cirugia.getId(), result.getId());
    }

    @Test
    void testGetCirugia_CirugiaNoExiste() {
        Long qId = quirofanoList.get(1).getId();
        assertThrows(EntityNotFoundException.class, () -> service.getCirugia(qId, 999L));

    }

    @Test
    void testReplaceCirugia() throws EntityNotFoundException {
        QuirofanoEntity quirofano = quirofanoList.get(0);
        CirugiaEntity nuevo = cirugiaList.get(2);

        List<CirugiaEntity> nuevaLista = new ArrayList<>();
        nuevaLista.add(nuevo);
        List<CirugiaEntity> result = service.replaceCirugias(quirofano.getId(), nuevaLista);
        assertNotNull(result);
        assertEquals(nuevo.getId(), result.get(0).getId());

        QuirofanoEntity updated = entityManager.find(QuirofanoEntity.class, quirofano.getId());
        assertNotNull(updated.getCirugias());
        assertEquals(1, updated.getCirugias().size());
        assertEquals(nuevo.getId(), updated.getCirugias().get(0).getId());
    }

    @Test
    void testReplaceCirugia_QuirofanoNoExiste() {
        CirugiaEntity nuevo = cirugiaList.get(2);
        List<CirugiaEntity> nuevaLista = new ArrayList<>();
        nuevaLista.add(nuevo);
        assertThrows(EntityNotFoundException.class, () -> service.replaceCirugias(999L, nuevaLista));
    }

   
}

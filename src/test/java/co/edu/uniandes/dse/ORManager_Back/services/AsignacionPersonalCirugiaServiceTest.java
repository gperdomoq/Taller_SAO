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

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionPersonalEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(AsignacionPersonalCirugiaService.class) 
public class AsignacionPersonalCirugiaServiceTest {

    @Autowired
    private AsignacionPersonalCirugiaService service;

    @Autowired
    private TestEntityManager entityManager;

    private final PodamFactory factory = new PodamFactoryImpl();

    private final List<AsignacionPersonalEntity> asignacionList = new ArrayList<>();
    private final List<CirugiaEntity> cirugiaList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("DELETE FROM AsignacionPersonalEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM CirugiaEntity").executeUpdate();
    }

    private void insertData() {
        // Cirugías
        for (int i = 0; i < 3; i++) {
            CirugiaEntity c = factory.manufacturePojo(CirugiaEntity.class);
            c.setId(null);
            entityManager.persist(c);
            cirugiaList.add(c);
        }

        // Asignaciones de personal
        for (int i = 0; i < 3; i++) {
            AsignacionPersonalEntity a = factory.manufacturePojo(AsignacionPersonalEntity.class);
            a.setId(null);
            entityManager.persist(a);
            asignacionList.add(a);
        }

        // Para que testGetCirugia() encuentre una cirugía en la asignación 0
        asignacionList.get(0).setCirugia(cirugiaList.get(0));
        entityManager.persist(asignacionList.get(0));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testAddCirugia() throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionList.get(0);
        CirugiaEntity cirugia = cirugiaList.get(0);

        CirugiaEntity result = service.addCirugia(asignacion.getId(), cirugia.getId());
        assertNotNull(result);
        assertEquals(cirugia.getId(), result.getId());

        AsignacionPersonalEntity updated = entityManager.find(AsignacionPersonalEntity.class, asignacion.getId());
        assertNotNull(updated.getCirugia());
        assertEquals(cirugia.getId(), updated.getCirugia().getId());
    }

    @Test
    void testAddCirugia_AsignacionNotFound() {
        CirugiaEntity cirugia = cirugiaList.get(0);
        assertThrows(EntityNotFoundException.class, () -> service.addCirugia(999L, cirugia.getId()));
    }

    @Test
    void testAddCirugia_CirugiaNotFound() {
        AsignacionPersonalEntity asignacion = asignacionList.get(0);
        assertThrows(EntityNotFoundException.class, () -> service.addCirugia(asignacion.getId(), 999L));
    }

    @Test
    void testGetCirugia() throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionList.get(0);
        CirugiaEntity cirugia = asignacion.getCirugia();

        CirugiaEntity result = service.getCirugia(asignacion.getId());
        assertNotNull(result);
        assertEquals(cirugia.getId(), result.getId());
    }

    /**
     * Borrar la cirugia de un asignacionEquipo
     */
    @Test
    void testGetCirugia_CirugiaNotFound() {
        AsignacionPersonalEntity asignacion = asignacionList.get(1); // detached por el clear()
        asignacion.setCirugia(null);
        entityManager.merge(asignacion);   // reatacha y actualiza
        entityManager.flush();

        assertThrows(EntityNotFoundException.class, () -> service.getCirugia(asignacion.getId()));
} 


    @Test
    void testReplaceCirugia() throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionList.get(0);
        CirugiaEntity nuevo = cirugiaList.get(2);

        CirugiaEntity result = service.replaceCirugia(asignacion.getId(), nuevo.getId());
        assertNotNull(result);
        assertEquals(nuevo.getId(), result.getId());

        AsignacionPersonalEntity db = entityManager.find(AsignacionPersonalEntity.class, asignacion.getId());
        assertEquals(nuevo.getId(), db.getCirugia().getId());
    }

    @Test
    void testReplaceCirugia_AsignacionNotFound() {
        CirugiaEntity nuevo = cirugiaList.get(2);
        assertThrows(EntityNotFoundException.class, () -> service.replaceCirugia(999L, nuevo.getId()));
    }

    @Test
    void testReplaceCirugia_CirugiaNotFound() {
        AsignacionPersonalEntity asignacion = asignacionList.get(0);
        assertThrows(EntityNotFoundException.class, () -> service.replaceCirugia(asignacion.getId(), 0L));
    }

    @Test
    void testRemoveCirugia() throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionList.get(0);

        service.removeCirugia(asignacion.getId());

        AsignacionPersonalEntity db = entityManager.find(AsignacionPersonalEntity.class, asignacion.getId());
        assertNull(db.getCirugia());
    }

    @Test
    void testRemoveCirugia_AsignacionNotFound() {
        assertThrows(EntityNotFoundException.class, () -> service.removeCirugia(999L));
    }
}

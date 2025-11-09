package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonalApoyoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(QuirofanoPersonalApoyoService.class)
class QuirofanoPersonalApoyoServiceTest {

    @Autowired
    private QuirofanoPersonalApoyoService service;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private QuirofanoEntity quirofano;
    private PersonalApoyoEntity personal;
    private List<PersonalApoyoEntity> personalList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("DELETE FROM QuirofanoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM PersonalApoyoEntity").executeUpdate();
    }

    private void insertData() {
        personal = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(personal);
        personalList.add(personal);

        quirofano = factory.manufacturePojo(QuirofanoEntity.class);
        entityManager.persist(quirofano);

        quirofano.getPersonalApoyo().add(personal);
        personal.getQuirofanos().add(quirofano);

        entityManager.persist(personal);
        entityManager.persist(quirofano);
    }

    @Test
    void testAsignarPersonal() throws EntityNotFoundException {
        PersonalApoyoEntity nuevoPersonal = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(nuevoPersonal);

        QuirofanoEntity result = service.asignarPersonal(quirofano.getId(), nuevoPersonal.getId());

        assertNotNull(result);
        assertTrue(result.getPersonalApoyo().contains(nuevoPersonal));
    }

    @Test
    void testRemoverPersonal() throws EntityNotFoundException {
        service.removerPersonal(quirofano.getId(), personal.getId());

        QuirofanoEntity q = entityManager.find(QuirofanoEntity.class, quirofano.getId());
        assertFalse(q.getPersonalApoyo().contains(personal));
    }

    @Test
    void testGetPersonalDeQuirofano() throws EntityNotFoundException {
        List<PersonalApoyoEntity> result = service.getPersonalDeQuirofano(quirofano.getId());
        assertEquals(1, result.size());
        assertTrue(result.contains(personal));
    }

    @Test
    void testReemplazarPersonal() throws EntityNotFoundException {
        PersonalApoyoEntity p1 = factory.manufacturePojo(PersonalApoyoEntity.class);
        PersonalApoyoEntity p2 = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(p1);
        entityManager.persist(p2);

        List<Long> nuevosIds = List.of(p1.getId(), p2.getId());

        List<PersonalApoyoEntity> result = service.reemplazarPersonal(quirofano.getId(), nuevosIds);

        assertEquals(2, result.size());
        assertTrue(result.contains(p1));
        assertTrue(result.contains(p2));
        assertFalse(result.contains(personal));

        QuirofanoEntity q = entityManager.find(QuirofanoEntity.class, quirofano.getId());
        assertEquals(2, q.getPersonalApoyo().size());
        assertTrue(q.getPersonalApoyo().contains(p1));
        assertTrue(q.getPersonalApoyo().contains(p2));
    }


    @Test
    void testAsignarPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.asignarPersonal(quirofano.getId(), 0L);
        });
    }

    @Test
    void testAsignarQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.asignarPersonal(0L, personal.getId());
        });
    }

    @Test
    void testRemoverPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.removerPersonal(quirofano.getId(), 0L);
        });
    }

    @Test
    void testRemoverQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.removerPersonal(0L, personal.getId());
        });
    }

    @Test
    void testGetPersonalDeQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.getPersonalDeQuirofano(0L);
        });
    }

    @Test
    void testReemplazarPersonalConQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.reemplazarPersonal(0L, List.of(personal.getId()));
        });
    }

    @Test
    void testReemplazarPersonalConPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.reemplazarPersonal(quirofano.getId(), List.of(0L));
        });
    }

    @Test
    void testAsignarPersonalDuplicadoNoDuplica() throws EntityNotFoundException {
        service.asignarPersonal(quirofano.getId(), personal.getId());
        service.asignarPersonal(quirofano.getId(), personal.getId());

        QuirofanoEntity q = entityManager.find(QuirofanoEntity.class, quirofano.getId());
        assertEquals(1, q.getPersonalApoyo().size());
    }

    @Test
    void testGetPersonalDeQuirofanoSinAsignaciones() throws EntityNotFoundException {
        QuirofanoEntity nuevoQuirofano = factory.manufacturePojo(QuirofanoEntity.class);
        entityManager.persist(nuevoQuirofano);

        List<PersonalApoyoEntity> result = service.getPersonalDeQuirofano(nuevoQuirofano.getId());
        assertTrue(result.isEmpty());
    }

    @Test
    void testAgregarPersonal() throws EntityNotFoundException {
        PersonalApoyoEntity nuevo = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(nuevo);

        PersonalApoyoEntity result = service.agregarPersonal(quirofano.getId(), nuevo.getId());

        assertNotNull(result);
        assertTrue(quirofano.getPersonalApoyo().contains(nuevo));
    }

    @Test
    void testAgregarPersonalConQuirofanoInexistente() {
        PersonalApoyoEntity nuevo = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(nuevo);

        assertThrows(EntityNotFoundException.class, () -> {
            service.agregarPersonal(0L, nuevo.getId());
        });
    }

    @Test
    void testObtenerPersonal() throws EntityNotFoundException {
        List<PersonalApoyoEntity> result = service.obtenerPersonal(quirofano.getId());
        assertEquals(1, result.size());
        assertTrue(result.contains(personal));
    }

    @Test
    void testObtenerPersonalConQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.obtenerPersonal(0L);
        });
    }

    @Test
    void testEliminarPersonal() throws EntityNotFoundException {
        service.eliminarPersonal(quirofano.getId(), personal.getId());

        QuirofanoEntity q = entityManager.find(QuirofanoEntity.class, quirofano.getId());
        assertFalse(q.getPersonalApoyo().contains(personal));
    }

    @Test
    void testEliminarPersonalConQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.eliminarPersonal(0L, personal.getId());
        });
    }

    @Test
    void testEliminarPersonalConPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.eliminarPersonal(quirofano.getId(), 0L);
        });
    }

}

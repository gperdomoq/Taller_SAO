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

import co.edu.uniandes.dse.ORManager_Back.entities.PersonalApoyoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(PersonalApoyoQuirofanoService.class)
class PersonalApoyoQuirofanoServiceTest {

    @Autowired
    private PersonalApoyoQuirofanoService service;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private PersonalApoyoEntity personal;
    private QuirofanoEntity quirofano;
    private List<PersonalApoyoEntity> personalList = new ArrayList<>();
    private List<QuirofanoEntity> quirofanoList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("DELETE FROM PersonalApoyoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM QuirofanoEntity").executeUpdate();
    }

    private void insertData() {
        personal = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(personal);
        personalList.add(personal);

        quirofano = factory.manufacturePojo(QuirofanoEntity.class);
        entityManager.persist(quirofano);
        quirofanoList.add(quirofano);

        personal.getQuirofanos().add(quirofano);
        quirofano.getPersonalApoyo().add(personal);
        entityManager.persist(personal);
        entityManager.persist(quirofano);
    }

    @Test
    void testAsignarPersonalAQuirofano() throws EntityNotFoundException {
        PersonalApoyoEntity nuevoPersonal = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(nuevoPersonal);

        QuirofanoEntity nuevoQuirofano = factory.manufacturePojo(QuirofanoEntity.class);
        entityManager.persist(nuevoQuirofano);

        PersonalApoyoEntity result = service.asignarPersonalAQuirofano(nuevoPersonal.getId(), nuevoQuirofano.getId());

        assertNotNull(result);
        assertTrue(result.getQuirofanos().contains(nuevoQuirofano));
        assertTrue(nuevoQuirofano.getPersonalApoyo().contains(result));
    }

    @Test
    void testRemoverPersonalDeQuirofano() throws EntityNotFoundException {
        service.removerPersonalDeQuirofano(personal.getId(), quirofano.getId());

        PersonalApoyoEntity p = entityManager.find(PersonalApoyoEntity.class, personal.getId());
        QuirofanoEntity q = entityManager.find(QuirofanoEntity.class, quirofano.getId());

        assertFalse(p.getQuirofanos().contains(quirofano));
        assertFalse(q.getPersonalApoyo().contains(personal));
    }

    @Test
    void testGetQuirofanosDePersonal() throws EntityNotFoundException {
        List<QuirofanoEntity> quirofanos = service.getQuirofanosDePersonal(personal.getId());
        assertEquals(1, quirofanos.size());
        assertTrue(quirofanos.contains(quirofano));
    }

    @Test
    void testGetPersonalDeQuirofano() throws EntityNotFoundException {
        List<PersonalApoyoEntity> personalListResult = service.getPersonalDeQuirofano(quirofano.getId());
        assertEquals(1, personalListResult.size());
        assertTrue(personalListResult.contains(personal));
    }

    @Test
    void testAsignarPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.asignarPersonalAQuirofano(0L, quirofano.getId());
        });
    }

    @Test
    void testAsignarQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.asignarPersonalAQuirofano(personal.getId(), 0L);
        });
    }

    @Test
    void testRemoverPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.removerPersonalDeQuirofano(0L, quirofano.getId());
        });
    }

    @Test
    void testRemoverQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.removerPersonalDeQuirofano(personal.getId(), 0L);
        });
    }

    @Test
    void testReemplazarQuirofanos() throws EntityNotFoundException {
        QuirofanoEntity q1 = factory.manufacturePojo(QuirofanoEntity.class);
        QuirofanoEntity q2 = factory.manufacturePojo(QuirofanoEntity.class);
        entityManager.persist(q1);
        entityManager.persist(q2);

        List<QuirofanoEntity> nuevos = List.of(q1, q2);

        List<QuirofanoEntity> result = service.reemplazarQuirofanos(personal.getId(), nuevos);

        assertEquals(2, result.size());
        assertTrue(result.contains(q1));
        assertTrue(result.contains(q2));

        assertFalse(result.contains(quirofano));
    }

    @Test
    void testAsignarPersonalDuplicadoNoDuplica() throws EntityNotFoundException {
        service.asignarPersonalAQuirofano(personal.getId(), quirofano.getId());
        service.asignarPersonalAQuirofano(personal.getId(), quirofano.getId());

        PersonalApoyoEntity p = entityManager.find(PersonalApoyoEntity.class, personal.getId());
        assertEquals(1, p.getQuirofanos().size());
    }

    @Test
    void testGetQuirofanosDePersonalSinAsignaciones() throws EntityNotFoundException {
        PersonalApoyoEntity nuevo = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(nuevo);

        List<QuirofanoEntity> result = service.getQuirofanosDePersonal(nuevo.getId());
        assertTrue(result.isEmpty());
    }

    @Test
        void testObtenerQuirofanos() throws EntityNotFoundException {
            List<QuirofanoEntity> result = service.obtenerQuirofanos(personal.getId());
            assertEquals(1, result.size());
            assertTrue(result.contains(quirofano));
        }

        @Test
        void testObtenerQuirofanosSinAsignaciones() throws EntityNotFoundException {
            PersonalApoyoEntity nuevo = factory.manufacturePojo(PersonalApoyoEntity.class);
            entityManager.persist(nuevo);

            List<QuirofanoEntity> result = service.obtenerQuirofanos(nuevo.getId());
            assertTrue(result.isEmpty());
        }

        @Test
        void testObtenerQuirofanosConPersonalInexistente() {
            assertThrows(EntityNotFoundException.class, () -> {
                service.obtenerQuirofanos(0L);
            });
        }


    @Test
    void testEliminarQuirofano() throws EntityNotFoundException {
        service.eliminarQuirofano(personal.getId(), quirofano.getId());

        PersonalApoyoEntity p = entityManager.find(PersonalApoyoEntity.class, personal.getId());
        assertFalse(p.getQuirofanos().contains(quirofano));
    }

    @Test
    void testEliminarQuirofanoConPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.eliminarQuirofano(0L, quirofano.getId());
        });
    }

    @Test
    void testEliminarQuirofanoConQuirofanoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.eliminarQuirofano(personal.getId(), 0L);
        });
    }

}

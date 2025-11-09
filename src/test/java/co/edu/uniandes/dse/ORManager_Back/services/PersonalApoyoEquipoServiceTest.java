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

import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonalApoyoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(PersonalApoyoEquipoService.class)
class PersonalApoyoEquipoServiceTest {

    @Autowired
    private PersonalApoyoEquipoService service;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private PersonalApoyoEntity personal;
    private EquipoEntity equipo;
    private List<PersonalApoyoEntity> personalList = new ArrayList<>();
    private List<EquipoEntity> equipoList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("DELETE FROM PersonalApoyoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM EquipoEntity").executeUpdate();
    }

    private void insertData() {
        personal = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(personal);
        personalList.add(personal);

        equipo = factory.manufacturePojo(EquipoEntity.class);
        entityManager.persist(equipo);
        equipoList.add(equipo);
        
        personal.getEquipos().add(equipo);
        equipo.getPersonalApoyo().add(personal);
        entityManager.persist(personal);
        entityManager.persist(equipo);
    }

    @Test
    void testAsignarEquipoAPersonal() throws EntityNotFoundException {
        PersonalApoyoEntity nuevoPersonal = factory.manufacturePojo(PersonalApoyoEntity.class);
        entityManager.persist(nuevoPersonal);

        EquipoEntity nuevoEquipo = factory.manufacturePojo(EquipoEntity.class);
        entityManager.persist(nuevoEquipo);

        PersonalApoyoEntity result = service.asignarEquipoAPersonal(nuevoPersonal.getId(), nuevoEquipo.getId());

        assertNotNull(result);
        assertTrue(result.getEquipos().contains(nuevoEquipo));
        assertTrue(nuevoEquipo.getPersonalApoyo().contains(result));
    }

    @Test
    void testRemoverEquipoDePersonal() throws EntityNotFoundException {
        service.removerEquipoDePersonal(personal.getId(), equipo.getId());

        PersonalApoyoEntity p = entityManager.find(PersonalApoyoEntity.class, personal.getId());
        EquipoEntity e = entityManager.find(EquipoEntity.class, equipo.getId());

        assertFalse(p.getEquipos().contains(equipo));
        assertFalse(e.getPersonalApoyo().contains(personal));
    }

    @Test
    void testGetEquiposDePersonal() throws EntityNotFoundException {
        List<EquipoEntity> equipos = service.getEquiposDePersonal(personal.getId());
        assertEquals(1, equipos.size());
        assertTrue(equipos.contains(equipo));
    }

    @Test
    void testGetPersonalDeEquipo() throws EntityNotFoundException {
        List<PersonalApoyoEntity> personalResult = service.getPersonalDeEquipo(equipo.getId());
        assertEquals(1, personalResult.size());
        assertTrue(personalResult.contains(personal));
    }

    @Test
    void testAsignarPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.asignarEquipoAPersonal(0L, equipo.getId());
        });
    }

    @Test
    void testAsignarEquipoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.asignarEquipoAPersonal(personal.getId(), 0L);
        });
    }

    @Test
    void testRemoverPersonalInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.removerEquipoDePersonal(0L, equipo.getId());
        });
    }

    @Test
    void testRemoverEquipoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.removerEquipoDePersonal(personal.getId(), 0L);
        });
    }
}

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

import co.edu.uniandes.dse.ORManager_Back.entities.AlertaConflictoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import({ AsignacionEquipoAlertaConflictoService.class })
class AsignacionEquipoAlertaConflictoServiceTest {

    @Autowired
    private AsignacionEquipoAlertaConflictoService service;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private AsignacionEquipoEntity asignacion;
    private List<AlertaConflictoEntity> alertasList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from AlertaConflictoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from AsignacionEquipoEntity").executeUpdate();
    }

    private void insertData() {
    EquipoEntity equipo = factory.manufacturePojo(EquipoEntity.class);
    entityManager.persist(equipo);
    asignacion = factory.manufacturePojo(AsignacionEquipoEntity.class);
    asignacion.setEquipo(equipo);
    entityManager.persist(asignacion);
    for (int i = 0; i < 3; i++) {
        AlertaConflictoEntity entity = factory.manufacturePojo(AlertaConflictoEntity.class);
        entity.setAsignacionEquipo(asignacion);
        entityManager.persist(entity);
        alertasList.add(entity);
        asignacion.getAlertas().add(entity);
    }
}


    @Test
    void testAddAlertaToAsignacion_success() throws EntityNotFoundException {
        AsignacionEquipoEntity otraAsignacion = factory.manufacturePojo(AsignacionEquipoEntity.class);
        EquipoEntity equipo = factory.manufacturePojo(EquipoEntity.class);
        entityManager.persist(equipo);
        otraAsignacion.setEquipo(equipo);
        entityManager.persist(otraAsignacion);

        AlertaConflictoEntity newAlerta = factory.manufacturePojo(AlertaConflictoEntity.class);
        newAlerta.setAsignacionEquipo(otraAsignacion);
        entityManager.persist(newAlerta);

        AlertaConflictoEntity result = service.createAlertaForAsignacion(asignacion.getId(), newAlerta);

        assertNotNull(result);
        assertEquals(asignacion.getId(), result.getAsignacionEquipo().getId());
        assertTrue(asignacion.getAlertas().contains(result));
    }



    @Test
    void testAddAlertaToAsignacion_invalidAsignacion() {
        AlertaConflictoEntity newAlerta = factory.manufacturePojo(AlertaConflictoEntity.class);
        newAlerta.setId(999L);

        assertThrows(EntityNotFoundException.class,
            () -> service.createAlertaForAsignacion(0L, newAlerta));
    }


    @Test
    void testGetAlertasByAsignacion_success() throws EntityNotFoundException {
        List<AlertaConflictoEntity> result = service.getAlertasByAsignacion(asignacion.getId());
        assertEquals(alertasList.size(), result.size());
        for (AlertaConflictoEntity item : alertasList) {
            assertTrue(result.contains(item));
        }
    }

    @Test
    void testGetAlertasByAsignacion_invalidAsignacion() {
        assertThrows(EntityNotFoundException.class, () -> service.getAlertasByAsignacion(0L));
    }

    @Test
    void testReplaceAlertas_success() throws EntityNotFoundException {
        List<AlertaConflictoEntity> nuevasAlertas = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            AlertaConflictoEntity entity = factory.manufacturePojo(AlertaConflictoEntity.class);
            entity.setAsignacionEquipo(asignacion);
            entityManager.persist(entity);
            nuevasAlertas.add(entity);
        }

        List<AlertaConflictoEntity> result = service.replaceAlertas(asignacion.getId(), nuevasAlertas);

        assertEquals(nuevasAlertas.size(), result.size());
        for (AlertaConflictoEntity item : nuevasAlertas) {
            assertTrue(asignacion.getAlertas().contains(item));
            assertEquals(asignacion.getId(), item.getAsignacionEquipo().getId());
        }
    }


    @Test
    void testReplaceAlertas_emptyList() throws EntityNotFoundException {
        List<AlertaConflictoEntity> result = service.replaceAlertas(asignacion.getId(), new ArrayList<>());

        assertTrue(result.isEmpty());
        assertTrue(asignacion.getAlertas().isEmpty());
    }

    @Test
    void testReplaceAlertas_invalidAsignacion() {
        List<AlertaConflictoEntity> nuevasAlertas = new ArrayList<>();
        assertThrows(EntityNotFoundException.class,
            () -> service.replaceAlertas(0L, nuevasAlertas));
    }

    @Test
    void testRemoveAlertaFromAsignacion_success() throws EntityNotFoundException {
        AlertaConflictoEntity targetAlerta = alertasList.get(0);

        service.removeAlertaFromAsignacion(asignacion.getId(), targetAlerta.getId());

        assertFalse(asignacion.getAlertas().contains(targetAlerta));
        assertNull(targetAlerta.getAsignacionEquipo());
    }

    @Test
    void testRemoveAlertaFromAsignacion_alertaNoAsociada() {
        AsignacionEquipoEntity otraAsignacion = factory.manufacturePojo(AsignacionEquipoEntity.class);
        EquipoEntity equipo = factory.manufacturePojo(EquipoEntity.class);
        entityManager.persist(equipo);
        otraAsignacion.setEquipo(equipo);
        entityManager.persist(otraAsignacion);

        AlertaConflictoEntity newAlerta = factory.manufacturePojo(AlertaConflictoEntity.class);
        newAlerta.setAsignacionEquipo(otraAsignacion);
        entityManager.persist(newAlerta);

        assertThrows(EntityNotFoundException.class,
            () -> service.removeAlertaFromAsignacion(asignacion.getId(), newAlerta.getId()));
    }


    @Test
    void testRemoveAlertaFromAsignacion_invalidAsignacion() {
        assertThrows(EntityNotFoundException.class,
            () -> service.removeAlertaFromAsignacion(0L, alertasList.get(0).getId()));
    }

    @Test
    void testRemoveAlertaFromAsignacion_invalidAlerta() {
        assertThrows(EntityNotFoundException.class,
            () -> service.removeAlertaFromAsignacion(asignacion.getId(), 0L));
    }
}

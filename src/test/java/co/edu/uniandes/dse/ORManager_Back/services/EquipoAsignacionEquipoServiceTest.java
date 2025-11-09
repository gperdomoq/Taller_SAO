package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(EquipoAsignacionEquipoService.class)
class EquipoAsignacionEquipoServiceTest {

    @Autowired
    private EquipoAsignacionEquipoService service;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<AsignacionEquipoEntity> asignacionList = new ArrayList<>();
    private List<EquipoEntity> equipoList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("DELETE FROM AsignacionEquipoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM EquipoEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            EquipoEntity equipo = factory.manufacturePojo(EquipoEntity.class);
            entityManager.persist(equipo);
            equipoList.add(equipo);
        }

        for (int i = 0; i < 3; i++) {
            AsignacionEquipoEntity asignacion = factory.manufacturePojo(AsignacionEquipoEntity.class);
            EquipoEntity equipo = equipoList.get(0);
            asignacion.setEquipo(equipo);
            entityManager.persist(asignacion);
            equipo.getAsignaciones().add(asignacion);
            asignacionList.add(asignacion);
        }
    
    }

    @Test
    void testAddAsignacion_success() throws EntityNotFoundException {
        AsignacionEquipoEntity asignacion = asignacionList.get(1);
        EquipoEntity equipo = equipoList.get(1);

        AsignacionEquipoEntity result = service.addAsignacion(equipo.getId(), asignacion);

        assertNotNull(result);
        assertEquals(asignacion.getId(), result.getId());

        EquipoEntity dbEquipo = entityManager.find(EquipoEntity.class, equipo.getId());
        assertTrue(dbEquipo.getAsignaciones().contains(asignacion));
    }

    @Test
    void testAddAsignacion_invalidEquipo() {
        AsignacionEquipoEntity asignacion = asignacionList.get(0);

        assertThrows(EntityNotFoundException.class, () -> {
            service.addAsignacion(0L, asignacion);
        });
    }


    @Test
    void testGetAsignaciones_success() throws EntityNotFoundException {
        EquipoEntity equipo = equipoList.get(0);

        List<AsignacionEquipoEntity> asignaciones = service.getAsignaciones(equipo.getId());

        assertNotNull(asignaciones);
        assertEquals(3, asignaciones.size());
        assertEquals(asignacionList.get(0).getId(), asignaciones.get(0).getId());
    }

    @Test
    void testGetAsignacion_success() throws EntityNotFoundException {
        AsignacionEquipoEntity asignacion = asignacionList.get(0);
        EquipoEntity equipo = asignacion.getEquipo();

        AsignacionEquipoEntity result = service.getAsignacion(equipo.getId(), asignacion.getId());

        assertNotNull(result);
        assertEquals(asignacion.getId(), result.getId());
    }

    @Test
    void testGetAsignacion_noAsociado() {
        AsignacionEquipoEntity asignacion = asignacionList.get(1);
        EquipoEntity equipo = equipoList.get(0);

        asignacion.setEquipo(null);
        equipo.getAsignaciones().remove(asignacion);

        assertThrows(EntityNotFoundException.class, () -> {
            service.getAsignacion(equipo.getId(), asignacion.getId());
        });
    }

    @Test
    void testUpdateAsignacion_success() throws EntityNotFoundException, IllegalOperationException {
        EquipoEntity equipo = equipoList.get(0);
        AsignacionEquipoEntity asignacion = asignacionList.get(0);

        AsignacionEquipoEntity actualizada = new AsignacionEquipoEntity();
        actualizada.setFechaInicio(LocalDateTime.of(2025, 1, 1, 4, 0));
        actualizada.setFechaFin(LocalDateTime.of(2025, 12, 31, 9, 0));

        AsignacionEquipoEntity result = service.updateAsignacion(equipo.getId(), asignacion.getId(), actualizada);

        assertNotNull(result);
        assertEquals(LocalDateTime.of(2025, 1, 1, 4, 0), result.getFechaInicio());
        assertEquals(LocalDateTime.of(2025, 12, 31, 9, 0), result.getFechaFin());

        AsignacionEquipoEntity db = entityManager.find(AsignacionEquipoEntity.class, asignacion.getId());
        assertEquals(LocalDateTime.of(2025, 1, 1, 4, 0), db.getFechaInicio());
        assertEquals(LocalDateTime.of(2025, 12, 31, 9, 0), db.getFechaFin());
    }

    @Test
    void testUpdateAsignacion_noEquipo() {
        AsignacionEquipoEntity actualizada = new AsignacionEquipoEntity();
        actualizada.setFechaInicio(LocalDateTime.now());
        actualizada.setFechaFin(LocalDateTime.now().plusDays(10));

        assertThrows(EntityNotFoundException.class, () -> {
            service.updateAsignacion(999L, asignacionList.get(0).getId(), actualizada);
        });
    }

    @Test
    void testUpdateAsignacion_noAsociada() {
        EquipoEntity equipo = equipoList.get(0);
        AsignacionEquipoEntity otraAsignacion = asignacionList.get(1);

        otraAsignacion.setEquipo(null);
        equipo.getAsignaciones().remove(otraAsignacion);

        AsignacionEquipoEntity actualizada = new AsignacionEquipoEntity();
        actualizada.setFechaInicio(LocalDateTime.now());
        actualizada.setFechaFin(LocalDateTime.now().plusDays(5));

        assertThrows(IllegalOperationException.class, () -> {
            service.updateAsignacion(equipo.getId(), otraAsignacion.getId(), actualizada);
        });
    }


    @Test
    void testRemoveAsignacion_success() throws EntityNotFoundException {
        AsignacionEquipoEntity asignacion = asignacionList.get(0);
        EquipoEntity equipo = asignacion.getEquipo();
        service.removeAsignacion(equipo.getId(), asignacion.getId());

        EquipoEntity dbEquipo = entityManager.find(EquipoEntity.class, equipo.getId());
        assertFalse(dbEquipo.getAsignaciones().contains(asignacion));
    }

    @Test
    void testRemoveAsignacion_invalid() {
        assertThrows(EntityNotFoundException.class, () -> {
            service.removeAsignacion(0L, 0L);
        });
    }
}

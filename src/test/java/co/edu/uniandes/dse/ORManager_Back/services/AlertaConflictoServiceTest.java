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

import co.edu.uniandes.dse.ORManager_Back.entities.AlertaConflictoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(AlertaConflictoService.class)
class AlertaConflictoServiceTest {
    
    @Autowired
    private AlertaConflictoService alertaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<AlertaConflictoEntity> alertaList = new ArrayList<>();

    private EquipoEntity equipo;
    private AsignacionEquipoEntity asignacion;

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from AlertaConflictoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from AsignacionEquipoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from EquipoEntity").executeUpdate();
        alertaList.clear();
    }

    private void insertData() {
        equipo = factory.manufacturePojo(EquipoEntity.class);
        entityManager.persist(equipo);

        asignacion = new AsignacionEquipoEntity();
        asignacion.setFechaInicio(LocalDateTime.now().minusDays(2));
        asignacion.setFechaFin(LocalDateTime.now().plusDays(2));
        asignacion.setEquipo(equipo);
        entityManager.persist(asignacion);

        for (int i = 0; i < 3; i++) {
            AlertaConflictoEntity entity = factory.manufacturePojo(AlertaConflictoEntity.class);
            entity.setTipo("Conflicto_" + i);
            entity.setFecha(LocalDateTime.now().minusDays(i));
            entity.setResuelto(false);
            entity.setMensaje("Mensaje de prueba "+ i);
            entity.setAsignacionEquipo(asignacion);

            entityManager.persist(entity);
            alertaList.add(entity);
        }
    }

    /**
     * Crear alerta exitosamente
     */
    @Test
    void testCreateAlerta() throws IllegalOperationException, EntityNotFoundException {
        AlertaConflictoEntity newEntity = factory.manufacturePojo(AlertaConflictoEntity.class);
        newEntity.setTipo("NuevoConflicto");
        newEntity.setFecha(LocalDateTime.now());
        newEntity.setResuelto(false);
        newEntity.setMensaje("Mensaje nuevo");
        newEntity.setAsignacionEquipo(asignacion);

        AlertaConflictoEntity result = alertaService.createAlerta(newEntity);

        assertNotNull(result);
        AlertaConflictoEntity entity = entityManager.find(AlertaConflictoEntity.class, result.getId());
        assertEquals("NuevoConflicto", entity.getTipo());
        assertEquals("Mensaje nuevo", entity.getMensaje());
        assertEquals(false, entity.isResuelto());
    }

    /**
     * Crear alerta con tipo inválido
     */
    @Test
    void testCreateAlertaWithInvalidTipo() {
        assertThrows(IllegalOperationException.class, () -> {
            AlertaConflictoEntity entity = alertaList.get(0);
            AlertaConflictoEntity pojoEntity = new AlertaConflictoEntity();
            pojoEntity.setTipo(""); // inválido
            pojoEntity.setFecha(LocalDateTime.now());
            pojoEntity.setAsignacionEquipo(asignacion);
            alertaService.updateAlerta(entity.getId(), pojoEntity);
        });
    }

    /**
     * Consultar todas las alertas
     */
    @Test
    void testGetAlertas() {
        List<AlertaConflictoEntity> list = alertaService.getAlertas();
        assertEquals(alertaList.size(), list.size());

        for (AlertaConflictoEntity entity : list) {
            boolean found = alertaList.stream()
                .anyMatch(stored -> stored.getId().equals(entity.getId()));
            assertTrue(found);
        }
    }

    /**
     * Consultar alerta válida
     */
    @Test
    void testGetAlerta() throws EntityNotFoundException {
        AlertaConflictoEntity entity = alertaList.get(0);
        AlertaConflictoEntity result = alertaService.getAlerta(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
        assertEquals(entity.getTipo(), result.getTipo());
    }

    /**
     * Consultar alerta inexistente
     */
    @Test
    void testGetInvalidAlerta() {
        assertThrows(EntityNotFoundException.class, () -> {
            alertaService.getAlerta(0L);
        });
    }

    /**
     * Actualizar alerta exitosamente
     */
    @Test
    void testUpdateAlerta() throws EntityNotFoundException, IllegalOperationException {
        AlertaConflictoEntity entity = alertaList.get(0);
        AlertaConflictoEntity pojoEntity = factory.manufacturePojo(AlertaConflictoEntity.class);
        pojoEntity.setTipo("Conflicto Actualizado");
        pojoEntity.setFecha(LocalDateTime.now());
        pojoEntity.setResuelto(true);
        pojoEntity.setMensaje("Mensaje actualizado");
        pojoEntity.setAsignacionEquipo(asignacion);

        alertaService.updateAlerta(entity.getId(), pojoEntity);

        AlertaConflictoEntity resp = entityManager.find(AlertaConflictoEntity.class, entity.getId());
        assertEquals(pojoEntity.getTipo(), resp.getTipo());
        assertEquals(pojoEntity.getMensaje(), resp.getMensaje());
        assertEquals(pojoEntity.isResuelto(), resp.isResuelto());
    }

    /**
     * Actualizar alerta inexistente
     */
    @Test
    void testUpdateInvalidAlerta() {
        assertThrows(EntityNotFoundException.class, () -> {
            AlertaConflictoEntity pojoEntity = factory.manufacturePojo(AlertaConflictoEntity.class);
            pojoEntity.setTipo("Inexistente");
            pojoEntity.setFecha(LocalDateTime.now());
            pojoEntity.setAsignacionEquipo(asignacion);
            alertaService.updateAlerta(0L, pojoEntity);
        });
    }

    /**
     * Actualizar alerta con tipo inválido
     */
    @Test
    void testUpdateAlertaWithInvalidTipo() {
        assertThrows(IllegalOperationException.class, () -> {
            AlertaConflictoEntity entity = alertaList.get(0);
            AlertaConflictoEntity pojoEntity = factory.manufacturePojo(AlertaConflictoEntity.class);
            pojoEntity.setTipo(""); // inválido
            pojoEntity.setFecha(LocalDateTime.now());
            pojoEntity.setAsignacionEquipo(asignacion);
            alertaService.updateAlerta(entity.getId(), pojoEntity);
        });
    }

    /**
     * Eliminar alerta existente
     */
    @Test
    void testDeleteAlerta() throws EntityNotFoundException {
        AlertaConflictoEntity entity = alertaList.get(0);
        alertaService.deleteAlerta(entity.getId());
        AlertaConflictoEntity deleted = entityManager.find(AlertaConflictoEntity.class, entity.getId());
        assertNull(deleted);
    }

    /**
     * Eliminar alerta inexistente
     */
    @Test
    void testDeleteInvalidAlerta() {
        assertThrows(EntityNotFoundException.class, () -> {
            alertaService.deleteAlerta(0L);
        });
    }
}

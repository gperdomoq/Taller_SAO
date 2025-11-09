package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(AsignacionEquipoService.class)
class AsignacionEquipoServiceTest {

    @Autowired
    private AsignacionEquipoService asignacionService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<AsignacionEquipoEntity> asignacionList = new ArrayList<>();
    private EquipoEntity equipo;

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from AsignacionEquipoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from EquipoEntity").executeUpdate();
        asignacionList.clear();
    }

    private void insertData() {
        equipo = factory.manufacturePojo(EquipoEntity.class);
        entityManager.persist(equipo);
        for (int i = 0; i < 3; i++) {
            AsignacionEquipoEntity entity = factory.manufacturePojo(AsignacionEquipoEntity.class);
            entity.setFechaInicio(LocalDateTime.now().plusHours(i));
            entity.setFechaFin(LocalDateTime.now().plusHours(i + 4));
            entity.setEquipo(equipo);

            entityManager.persist(entity);
            asignacionList.add(entity);
        }
    }

    /**
     * Crear asignación exitosa
     */
    @Test
    void testCreateAsignacion() throws IllegalOperationException, EntityNotFoundException {
        AsignacionEquipoEntity newEntity = factory.manufacturePojo(AsignacionEquipoEntity.class);
        newEntity.setFechaInicio(LocalDateTime.now());
        newEntity.setFechaFin(LocalDateTime.now().plusHours(5));
        newEntity.setEquipo(equipo);

        AsignacionEquipoEntity result = asignacionService.createAsignacion(newEntity);

        assertNotNull(result);
        AsignacionEquipoEntity entity = entityManager.find(AsignacionEquipoEntity.class, result.getId());
        assertEquals(newEntity.getFechaInicio(), entity.getFechaInicio());
        assertEquals(newEntity.getFechaFin(), entity.getFechaFin());
        assertEquals(equipo.getId(), entity.getEquipo().getId());
    }

    /**
     * Crear asignación con fechaInicio nula
     */
    @Test
    void testCreateAsignacionWithNullInicio() {
        assertThrows(IllegalOperationException.class, () -> {
            AsignacionEquipoEntity newEntity = factory.manufacturePojo(AsignacionEquipoEntity.class);
            newEntity.setFechaInicio(null);
            newEntity.setFechaFin(LocalDateTime.now().plusHours(2));
            newEntity.setEquipo(equipo);
            asignacionService.createAsignacion(newEntity);
        });
    }

    /**
     * Crear asignación con fechaFin nula
     */
    @Test
    void testCreateAsignacionWithNullFin() {
        assertThrows(IllegalOperationException.class, () -> {
            AsignacionEquipoEntity newEntity = factory.manufacturePojo(AsignacionEquipoEntity.class);
            newEntity.setFechaInicio(LocalDateTime.now());
            newEntity.setFechaFin(null);
            newEntity.setEquipo(equipo);
            asignacionService.createAsignacion(newEntity);
        });
    }

    /**
     * Consultar todas las asignaciones
     */
    @Test
    void testGetAsignaciones() {
        List<AsignacionEquipoEntity> list = asignacionService.getAsignaciones();
        assertEquals(asignacionList.size(), list.size());

        for (AsignacionEquipoEntity entity : list) {
            boolean found = asignacionList.stream()
                .anyMatch(stored -> stored.getId().equals(entity.getId()));
            assertTrue(found);
        }
    }

    /**
     * Consultar asignación existente
     */
    @Test
    void testGetAsignacion() throws EntityNotFoundException {
        AsignacionEquipoEntity entity = asignacionList.get(0);
        AsignacionEquipoEntity result = asignacionService.getAsignacion(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
    }

    /**
     * Consultar asignación inexistente
     */
    @Test
    void testGetInvalidAsignacion() {
        assertThrows(EntityNotFoundException.class, () -> {
            asignacionService.getAsignacion(0L);
        });
    }

    /**
     * Actualizar asignación exitosa
     */
    @Test
    void testUpdateAsignacion() throws EntityNotFoundException, IllegalOperationException {

        AsignacionEquipoEntity entity = asignacionList.get(0);

        EquipoEntity equipoExistente;
        if (entity.getEquipo() != null) {
            equipoExistente = entityManager.find(EquipoEntity.class, entity.getEquipo().getId());
        } else {
            equipoExistente = new EquipoEntity();
            equipoExistente.setCodigoInventario("EQ-TEST-001");
            equipoExistente.setNombre("Equipo Test");
            equipoExistente.setTipo("Tipo Test");
            equipoExistente.setEstado(EquipoEntity.ESTADOEQUIPO.DISPONIBLE);
            entityManager.persist(equipoExistente);
            entity.setEquipo(equipoExistente);
        }
        CirugiaEntity cirugiaExistente;
        if (entity.getCirugia() != null) {
            cirugiaExistente = entityManager.find(CirugiaEntity.class, entity.getCirugia().getId());
        } else {
            cirugiaExistente = new CirugiaEntity();
            cirugiaExistente.setProcedimiento("Cirugía Test");
            cirugiaExistente.setFecha(LocalDate.now());
            cirugiaExistente.setHoraInicio(LocalTime.of(10, 0));
            cirugiaExistente.setHoraFin(LocalTime.of(12, 0));
            entityManager.persist(cirugiaExistente);
            entity.setCirugia(cirugiaExistente);
        }

        AsignacionEquipoEntity pojoEntity = factory.manufacturePojo(AsignacionEquipoEntity.class);
        pojoEntity.setFechaInicio(LocalDateTime.now().plusHours(1));
        pojoEntity.setFechaFin(LocalDateTime.now().plusHours(6));
        pojoEntity.setEquipo(equipoExistente);
        pojoEntity.setCirugia(cirugiaExistente);

        asignacionService.updateAsignacion(entity.getId(), pojoEntity);

        AsignacionEquipoEntity resp = entityManager.find(AsignacionEquipoEntity.class, entity.getId());
        assertEquals(pojoEntity.getFechaInicio(), resp.getFechaInicio());
        assertEquals(pojoEntity.getFechaFin(), resp.getFechaFin());
        assertEquals(equipoExistente.getId(), resp.getEquipo().getId());
        assertEquals(cirugiaExistente.getId(), resp.getCirugia().getId());
    }



    /**
     * Actualizar asignación inexistente
     */
    @Test
    void testUpdateInvalidAsignacion() {
        assertThrows(EntityNotFoundException.class, () -> {
            AsignacionEquipoEntity pojoEntity = factory.manufacturePojo(AsignacionEquipoEntity.class);
            pojoEntity.setFechaInicio(LocalDateTime.now());
            pojoEntity.setFechaFin(LocalDateTime.now().plusHours(3));
            pojoEntity.setEquipo(equipo);
            asignacionService.updateAsignacion(0L, pojoEntity);
        });
    }

    /**
     * Actualizar asignación con fechaInicio nula
     */
    @Test
    void testUpdateAsignacionWithNullInicio() {
        assertThrows(IllegalOperationException.class, () -> {
            AsignacionEquipoEntity entity = asignacionList.get(0);
            AsignacionEquipoEntity pojoEntity = factory.manufacturePojo(AsignacionEquipoEntity.class);
            pojoEntity.setFechaInicio(null);
            pojoEntity.setFechaFin(LocalDateTime.now().plusHours(3));
            pojoEntity.setEquipo(equipo);
            asignacionService.updateAsignacion(entity.getId(), pojoEntity);
        });
    }

    /**
     * Actualizar asignación con fechaFin nula
     */
    @Test
    void testUpdateAsignacionWithNullFin() {
        assertThrows(IllegalOperationException.class, () -> {
            AsignacionEquipoEntity entity = asignacionList.get(0);
            AsignacionEquipoEntity pojoEntity = factory.manufacturePojo(AsignacionEquipoEntity.class);
            pojoEntity.setFechaInicio(LocalDateTime.now());
            pojoEntity.setFechaFin(null);
            pojoEntity.setEquipo(equipo);
            asignacionService.updateAsignacion(entity.getId(), pojoEntity);
        });
    }

    /**
     * Eliminar asignación existente
     */
    @Test
    void testDeleteAsignacion() throws EntityNotFoundException {
        AsignacionEquipoEntity entity = asignacionList.get(0);
        asignacionService.deleteAsignacion(entity.getId());
        AsignacionEquipoEntity deleted = entityManager.find(AsignacionEquipoEntity.class, entity.getId());
        assertNull(deleted);
    }

    /**
     * Eliminar asignación inexistente
     */
    @Test
    void testDeleteInvalidAsignacion() {
        assertThrows(EntityNotFoundException.class, () -> {
            asignacionService.deleteAsignacion(0L);
        });
    }
}

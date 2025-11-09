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
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(EquipoService.class)
class EquipoServiceTest {

    @Autowired
    private EquipoService equipoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<EquipoEntity> equipoList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from EquipoEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            EquipoEntity entity = factory.manufacturePojo(EquipoEntity.class);
            entity.setNombre("Equipo " + i);
            entityManager.persist(entity);
            equipoList.add(entity);
        }
    }

    /**
     * Crear equipo exitoso
     */
    @Test
    void testCreateEquipo() throws IllegalOperationException {
        EquipoEntity newEntity = factory.manufacturePojo(EquipoEntity.class);
        newEntity.setNombre("Nuevo Equipo");

        EquipoEntity result = equipoService.createEquipo(newEntity);

        assertNotNull(result);
        EquipoEntity entity = entityManager.find(EquipoEntity.class, result.getId());
        assertEquals(newEntity.getNombre(), entity.getNombre());
        assertEquals(newEntity.getEstado(), entity.getEstado());
    }

    /**
     * Crear equipo con nombre nulo
     */
    @Test
    void testCreateEquipoWithNullNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            EquipoEntity newEntity = factory.manufacturePojo(EquipoEntity.class);
            newEntity.setNombre(null);
            equipoService.createEquipo(newEntity);
        });
    }

    /**
     * Crear equipo con nombre vacío
     */
    @Test
    void testCreateEquipoWithEmptyNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            EquipoEntity newEntity = factory.manufacturePojo(EquipoEntity.class);
            newEntity.setNombre("");
            equipoService.createEquipo(newEntity);
        });
    }

    /**
     * Consultar todos los equipos
     */
    @Test
    void testGetEquipos() {
        List<EquipoEntity> list = equipoService.getEquipos();
        assertEquals(equipoList.size(), list.size());

        for (EquipoEntity entity : list) {
            boolean found = equipoList.stream()
                .anyMatch(stored -> stored.getId().equals(entity.getId()));
            assertTrue(found);
        }
    }

    /**
     * Consultar equipo existente
     */
    @Test
    void testGetEquipo() throws EntityNotFoundException {
        EquipoEntity entity = equipoList.get(0);
        EquipoEntity result = equipoService.getEquipo(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
    }

    /**
     * Consultar equipo inexistente
     */
    @Test
    void testGetInvalidEquipo() {
        assertThrows(EntityNotFoundException.class, () -> {
            equipoService.getEquipo(0L);
        });
    }

    /**
     * Actualizar equipo exitoso
     */
    @Test
    void testUpdateEquipo() throws EntityNotFoundException, IllegalOperationException {
        EquipoEntity entity = equipoList.get(0);
        EquipoEntity pojoEntity = factory.manufacturePojo(EquipoEntity.class);
        pojoEntity.setNombre("Equipo Actualizado");

        equipoService.updateEquipo(entity.getId(), pojoEntity);

        EquipoEntity resp = entityManager.find(EquipoEntity.class, entity.getId());
        assertEquals(pojoEntity.getNombre(), resp.getNombre());
        assertEquals(pojoEntity.getEstado(), resp.getEstado());
    }

    /**
     * Actualizar equipo inexistente
     */
    @Test
    void testUpdateInvalidEquipo() {
        assertThrows(EntityNotFoundException.class, () -> {
            EquipoEntity pojoEntity = factory.manufacturePojo(EquipoEntity.class);
            pojoEntity.setNombre("Equipo X");
            equipoService.updateEquipo(0L, pojoEntity);
        });
    }

    /**
     * Actualizar equipo con nombre nulo
     */
    @Test
    void testUpdateEquipoWithNullNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            EquipoEntity entity = equipoList.get(0);
            EquipoEntity pojoEntity = factory.manufacturePojo(EquipoEntity.class);
            pojoEntity.setNombre(null);
            equipoService.updateEquipo(entity.getId(), pojoEntity);
        });
    }

    /**
     * Actualizar equipo con nombre vacío
     */
    @Test
    void testUpdateEquipoWithEmptyNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            EquipoEntity entity = equipoList.get(0);
            EquipoEntity pojoEntity = factory.manufacturePojo(EquipoEntity.class);
            pojoEntity.setNombre("");
            equipoService.updateEquipo(entity.getId(), pojoEntity);
        });
    }

    /**
     * Eliminar equipo existente
     */
    @Test
    void testDeleteEquipo() throws EntityNotFoundException {
        EquipoEntity entity = equipoList.get(0);
        equipoService.deleteEquipo(entity.getId());
        EquipoEntity deleted = entityManager.find(EquipoEntity.class, entity.getId());
        assertNull(deleted);
    }

    /**
     * Eliminar equipo inexistente
     */
    @Test
    void testDeleteInvalidEquipo() {
        assertThrows(EntityNotFoundException.class, () -> {
            equipoService.deleteEquipo(0L);
        });
    }
}

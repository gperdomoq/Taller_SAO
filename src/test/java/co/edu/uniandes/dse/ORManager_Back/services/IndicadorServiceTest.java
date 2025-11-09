package co.edu.uniandes.dse.ORManager_Back.services;


import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.IndicadorEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(IndicadorService.class)
class IndicadorServiceTest {

    @Autowired
    private IndicadorService indicadorService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<IndicadorEntity> indicadorList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from IndicadorEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            IndicadorEntity entity = factory.manufacturePojo(IndicadorEntity.class);
            entity.setNombre("Mario");
            entity.setDescripcion("Cardiologo");
            entity.setValor(85.5f);
            entity.setPeriodo("2023-Q1");

            entityManager.persist(entity);
            indicadorList.add(entity);
        }
    }

    /**
     * Crear asignación exitosa
     */
    @Test
    void testCreateIndicador() throws IllegalOperationException {
        IndicadorEntity newEntity = factory.manufacturePojo(IndicadorEntity.class);
        newEntity.setNombre("Mario");
        newEntity.setDescripcion("Cardiologo");
        newEntity.setValor(85.5f);
        newEntity.setPeriodo("2023-Q1");


        IndicadorEntity result = indicadorService.createIndicador(newEntity);

        assertNotNull(result);
        IndicadorEntity entity = entityManager.find(IndicadorEntity.class, result.getId());
        assertEquals(newEntity.getNombre(), entity.getNombre());
        assertEquals(newEntity.getDescripcion(), entity.getDescripcion());
        assertEquals(newEntity.getValor(), entity.getValor());
        assertEquals(newEntity.getPeriodo(), entity.getPeriodo());

    }

    /**
     * Crear asignación con fechaInicio nula
     */
    @Test
    void testCreateIndicadorWithNullNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            IndicadorEntity newEntity = factory.manufacturePojo(IndicadorEntity.class);
            newEntity.setNombre(null);
            newEntity.setDescripcion("Cardiologo");
            newEntity.setValor(85.5f);
            newEntity.setPeriodo("2023-Q1");
            indicadorService.createIndicador(newEntity);
        });
    }

    /**
     * Crear asignación con fechaFin nula
     */
    @Test
    void testCreateIndicadorWithNullDescripcion() {
        assertThrows(IllegalOperationException.class, () -> {
            IndicadorEntity newEntity = factory.manufacturePojo(IndicadorEntity.class);
            newEntity.setNombre("Mario");
            newEntity.setDescripcion(null);
            newEntity.setValor(85.5f);
            newEntity.setPeriodo("2023-Q1");
            indicadorService.createIndicador(newEntity);
        });
    }

    @Test
    void testCreateIndicadorWithNullValor() {
        assertThrows(IllegalOperationException.class, () -> {
            IndicadorEntity newEntity = factory.manufacturePojo(IndicadorEntity.class);
            newEntity.setNombre("Mario");
            newEntity.setDescripcion("Cardiologo");
            newEntity.setValor(null);
            newEntity.setPeriodo("2023-Q1");
            indicadorService.createIndicador(newEntity);
        });
    }


    @Test
    void testCreateIndicadorWithNullPeriodo() {
        assertThrows(IllegalOperationException.class, () -> {
            IndicadorEntity newEntity = factory.manufacturePojo(IndicadorEntity.class);
            newEntity.setNombre("Mario");
            newEntity.setDescripcion("Cardiologo");
            newEntity.setValor(85.5f);
            newEntity.setPeriodo(null);
            indicadorService.createIndicador(newEntity);
        });
    }

    

    /**
     * Consultar todas las indicadores
     */
    @Test
    void testGetIndicadores() {
        List<IndicadorEntity> list = indicadorService.getIndicadores();
        assertEquals(indicadorList.size(), list.size());

        for (IndicadorEntity entity : list) {
            boolean found = indicadorList.stream()
                .anyMatch(stored -> stored.getId().equals(entity.getId()));
            assertTrue(found);
        }
    }

    /**
     * Consultar asignación existente
     */
    @Test
    void testGetIndicador() throws EntityNotFoundException {
        IndicadorEntity entity = indicadorList.get(0);
        IndicadorEntity result = indicadorService.getIndicador(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
    }

    /**
     * Consultar asignación inexistente
     */
    @Test
    void testGetInvalidIndicador() {
        assertThrows(EntityNotFoundException.class, () -> {
            indicadorService.getIndicador(0L);
        });
    }

    /**
     * Actualizar asignación exitosa
     */
    @Test
    void testUpdateIndicador() throws EntityNotFoundException, IllegalOperationException {
        IndicadorEntity entity = indicadorList.get(0);
        IndicadorEntity pojoEntity = factory.manufacturePojo(IndicadorEntity.class);
        pojoEntity.setNombre("Mario");
        pojoEntity.setDescripcion("Cardiologo");
        pojoEntity.setValor(85.5f);
        pojoEntity.setPeriodo("2023-Q1");

        indicadorService.updateIndicador(entity.getId(), pojoEntity);

        IndicadorEntity resp = entityManager.find(IndicadorEntity.class, entity.getId());
        assertEquals(pojoEntity.getNombre(), resp.getNombre());
        assertEquals(pojoEntity.getDescripcion(), resp.getDescripcion());
        assertEquals(pojoEntity.getValor(), resp.getValor());
        assertEquals(pojoEntity.getPeriodo(), resp.getPeriodo());
    
    }

    /**
     * Actualizar asignación inexistente
     */
    @Test
    void testUpdateInvalidIndicador() {
        assertThrows(EntityNotFoundException.class, () -> {
            IndicadorEntity pojoEntity = factory.manufacturePojo(IndicadorEntity.class);
            pojoEntity.setNombre("Mario");
            pojoEntity.setDescripcion("Cardiologo");
            pojoEntity.setValor(85.5f);
            pojoEntity.setPeriodo("2023-Q1");
            indicadorService.updateIndicador(0L, pojoEntity);
        });
    }

    /**
     * Actualizar  con fechaInicio nula
     */
    @Test
    void testUpdateIndicadorWithNullNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            IndicadorEntity entity = indicadorList.get(0);
            IndicadorEntity pojoEntity = factory.manufacturePojo(IndicadorEntity.class);
            pojoEntity.setNombre(null);
            pojoEntity.setDescripcion("Cardiologo");
            pojoEntity.setValor(85.5f);
            pojoEntity.setPeriodo("2023-Q1");
            indicadorService.updateIndicador(entity.getId(), pojoEntity);
        });
    }

    /**
     * Actualizar asignación con fechaFin nula
     */
    @Test
    void testUpdateIndicadorWithNullDescripcion() {
        assertThrows(IllegalOperationException.class, () -> {
            IndicadorEntity entity = indicadorList.get(0);
            IndicadorEntity pojoEntity = factory.manufacturePojo(IndicadorEntity.class);
            pojoEntity.setNombre("Mario");
            pojoEntity.setDescripcion(null);
            pojoEntity.setValor(85.5f);
            pojoEntity.setPeriodo("2023-Q1");
            indicadorService.updateIndicador(entity.getId(), pojoEntity);
        });
    }

    @Test
    void testUpdateIndicadorWithNullValor() {
        assertThrows(IllegalOperationException.class, () -> {
            IndicadorEntity entity = indicadorList.get(0);
            IndicadorEntity pojoEntity = factory.manufacturePojo(IndicadorEntity.class);
            pojoEntity.setNombre("Mario");
            pojoEntity.setDescripcion(null);
            pojoEntity.setValor(null);
            pojoEntity.setPeriodo("2023-Q1");
            indicadorService.updateIndicador(entity.getId(), pojoEntity);
        });
    }

    @Test
    void testUpdateIndicadorWithNullPeriodo() {
        assertThrows(IllegalOperationException.class, () -> {
            IndicadorEntity entity = indicadorList.get(0);
            IndicadorEntity pojoEntity = factory.manufacturePojo(IndicadorEntity.class);
            pojoEntity.setNombre("Mario");
            pojoEntity.setDescripcion(null);
            pojoEntity.setValor(null);
            pojoEntity.setPeriodo(null);
            indicadorService.updateIndicador(entity.getId(), pojoEntity);
        });
    }

    /**
     * Eliminar asignación existente
     */
    @Test
    void testDeleteIndicador() throws EntityNotFoundException {
        IndicadorEntity entity = indicadorList.get(0);
        indicadorService.deleteIndicador(entity.getId());
        IndicadorEntity deleted = entityManager.find(IndicadorEntity.class, entity.getId());
        assertNull(deleted);
    }

    /**
     * Eliminar asignación inexistente
     */
    @Test
    void testDeleteInvalidIndicador() {
        assertThrows(EntityNotFoundException.class, () -> {
            indicadorService.deleteIndicador(0L);
        });
    }
}

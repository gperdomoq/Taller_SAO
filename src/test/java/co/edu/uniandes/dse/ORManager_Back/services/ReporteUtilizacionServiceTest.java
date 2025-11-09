package co.edu.uniandes.dse.ORManager_Back.services;


import java.util.ArrayList;
import java.util.Date;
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

import co.edu.uniandes.dse.ORManager_Back.entities.ReporteUtilizacionEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(ReporteUtilizacionService.class)
class ReporteUtilizacionServiceTest {

    @Autowired
    private ReporteUtilizacionService reporteUtilizacionService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<ReporteUtilizacionEntity> reporteUtilizacionList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from ReporteUtilizacionEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            ReporteUtilizacionEntity entity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
            entity.setFechaGeneracion(new Date());
            entity.setRango("2023-Q" + (i + 1));

            entityManager.persist(entity);
            reporteUtilizacionList.add(entity);
        }
    }

    /**
     * Crear asignación exitosa
     */
    @Test
    void testCreateReporteUtilizacion() throws IllegalOperationException {
        ReporteUtilizacionEntity newEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
        newEntity.setFechaGeneracion(new Date());
        newEntity.setRango("2023-Q" + 4);



        ReporteUtilizacionEntity result = reporteUtilizacionService.createReporteUtilizacion(newEntity);

        assertNotNull(result);
        ReporteUtilizacionEntity entity = entityManager.find(ReporteUtilizacionEntity.class, result.getId());
        assertEquals(newEntity.getFechaGeneracion().getTime(), entity.getFechaGeneracion().getTime());
        assertEquals(newEntity.getRango(), entity.getRango());
        

    }

    /**
     * Crear asignación con fechaInicio nula
     */
    @Test
    void testCreateReporteUtilizacionWithNullFechaGeneracion() {
        assertThrows(IllegalOperationException.class, () -> {
            ReporteUtilizacionEntity newEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
            newEntity.setFechaGeneracion(null);
            newEntity.setRango("2023-Q" + 4);
            
            reporteUtilizacionService.createReporteUtilizacion(newEntity);
        });
    }

    /**
     * Crear asignación con fechaFin nula
     */
    @Test
    void testCreateReporteUtilizacionWithNullRango() {
        assertThrows(IllegalOperationException.class, () -> {
            ReporteUtilizacionEntity newEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
            newEntity.setFechaGeneracion(new Date());
            newEntity.setRango(null);
            reporteUtilizacionService.createReporteUtilizacion(newEntity);
        });
    }

    

    

    /**
     * Consultar todas las reporteUtilizaciones
     */
    @Test
    void testGetReportes() {
        List<ReporteUtilizacionEntity> list = reporteUtilizacionService.getReportes();
        assertEquals(reporteUtilizacionList.size(), list.size());

        for (ReporteUtilizacionEntity entity : list) {
            boolean found = reporteUtilizacionList.stream()
                .anyMatch(stored -> stored.getId().equals(entity.getId()));
            assertTrue(found);
        }
    }

    /**
     * Consultar asignación existente
     */
    @Test
    void testGetReporteUtilizacion() throws EntityNotFoundException {
        ReporteUtilizacionEntity entity = reporteUtilizacionList.get(0);
        ReporteUtilizacionEntity result = reporteUtilizacionService.getReporte(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
    }

    /**
     * Consultar asignación inexistente
     */
    @Test
    void testGetInvalidReporteUtilizacion() {
        assertThrows(EntityNotFoundException.class, () -> {
            reporteUtilizacionService.getReporte(0L);
        });
    }

    /**
     * Actualizar asignación exitosa
     */

    @Test
    void testUpdateReporteUtilizacion() throws EntityNotFoundException, IllegalOperationException {
        ReporteUtilizacionEntity entity = reporteUtilizacionList.get(0);
        ReporteUtilizacionEntity pojoEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
        pojoEntity.setFechaGeneracion(new Date());
        pojoEntity.setRango("2023-Q" + 4);

        pojoEntity.setId(entity.getId());

        reporteUtilizacionService.updateReporte(entity.getId(), pojoEntity);


        entityManager.flush();
        entityManager.clear();

        ReporteUtilizacionEntity resp = entityManager.find(ReporteUtilizacionEntity.class, entity.getId());

        assertEquals(pojoEntity.getFechaGeneracion().getTime() / 1000, resp.getFechaGeneracion().getTime() / 1000);

        assertEquals(pojoEntity.getRango(), resp.getRango());
}

    /**
     * Actualizar asignación inexistente
     */
    @Test
    void testUpdateInvalidReporteUtilizacion() {
        assertThrows(EntityNotFoundException.class, () -> {
            ReporteUtilizacionEntity pojoEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
            pojoEntity.setFechaGeneracion(new Date());
            pojoEntity.setRango("2023-Q" + 4);
            
            reporteUtilizacionService.updateReporte(0L, pojoEntity);
        });
    }

    /**
     * Actualizar  con fechaInicio nula
     */
    @Test
    void testUpdateReporteUtilizacionWithNullFechaGeneracion() {
        assertThrows(IllegalOperationException.class, () -> {
            ReporteUtilizacionEntity entity = reporteUtilizacionList.get(0);
            ReporteUtilizacionEntity pojoEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
            pojoEntity.setFechaGeneracion(null);
            pojoEntity.setRango("2023-Q" + 4);
            
            reporteUtilizacionService.updateReporte(entity.getId(), pojoEntity);
        });
    }

    /**
     * Actualizar asignación con fechaFin nula
     */
    @Test
    void testUpdateReporteUtilizacionWithNullRango() {
        assertThrows(IllegalOperationException.class, () -> {
            ReporteUtilizacionEntity entity = reporteUtilizacionList.get(0);
            ReporteUtilizacionEntity pojoEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
            pojoEntity.setFechaGeneracion(new Date());
            pojoEntity.setRango(null);

            reporteUtilizacionService.updateReporte(entity.getId(), pojoEntity);
        });
    }

    @Test
    void testUpdateReporteUtilizacionWithNullValor() {
        assertThrows(IllegalOperationException.class, () -> {
            ReporteUtilizacionEntity entity = reporteUtilizacionList.get(0);
            ReporteUtilizacionEntity pojoEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
            pojoEntity.setFechaGeneracion(new Date());
            pojoEntity.setRango(null);
         
            reporteUtilizacionService.updateReporte(entity.getId(), pojoEntity);
        });
    }

    @Test
    void testUpdateReporteUtilizacionWithNullPeriodo() {
        assertThrows(IllegalOperationException.class, () -> {
            ReporteUtilizacionEntity entity = reporteUtilizacionList.get(0);
            ReporteUtilizacionEntity pojoEntity = factory.manufacturePojo(ReporteUtilizacionEntity.class);
            pojoEntity.setFechaGeneracion(new Date());
            pojoEntity.setRango(null);
            
            reporteUtilizacionService.updateReporte(entity.getId(), pojoEntity);
        });
    }

    /**
     * Eliminar asignación existente
     */
    @Test
    void testDeleteReporteUtilizacion() throws EntityNotFoundException {
        ReporteUtilizacionEntity entity = reporteUtilizacionList.get(0);
        reporteUtilizacionService.deleteReporte(entity.getId());
        ReporteUtilizacionEntity deleted = entityManager.find(ReporteUtilizacionEntity.class, entity.getId());
        assertNull(deleted);
    }

    /**
     * Eliminar asignación inexistente
     */
    @Test
    void testDeleteInvalidReporte() {
        assertThrows(EntityNotFoundException.class, () -> {
            reporteUtilizacionService.deleteReporte(0L);
        });
    }
}

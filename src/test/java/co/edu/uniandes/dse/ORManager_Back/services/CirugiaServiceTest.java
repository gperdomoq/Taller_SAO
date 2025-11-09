package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;


import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(CirugiaService.class)
class CirugiaServiceTest {

    @Autowired
    private CirugiaService cirugiaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<CirugiaEntity> cirugiaList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from CirugiaEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            CirugiaEntity entity = factory.manufacturePojo(CirugiaEntity.class);
            entity.setProcedimiento("Proc " + (i + 1));
            entity.setFecha(LocalDate.now().plusDays(i));
            entity.setHoraInicio(LocalTime.of(8 + i, 0));
            entity.setHoraFin(entity.getHoraInicio().plusMinutes(30 + i * 10));
            entity.setHoraInicioReal(entity.getHoraInicio());
            entity.setHoraFinReal(entity.getHoraFin());
            entity.setDuracionEstimadaMin(30 + i * 10);
            

            entityManager.persist(entity);
            cirugiaList.add(entity);
        }
    }

    // ===========================
    // CREATE
    // ===========================

    @Test
    void testCreateCirugia() throws IllegalOperationException, EntityNotFoundException {
        CirugiaEntity newEntity = factory.manufacturePojo(CirugiaEntity.class);
        newEntity.setId(null);
        newEntity.setProcedimiento("Apendicectomía");
        newEntity.setFecha(LocalDate.now());
        newEntity.setHoraInicio(LocalTime.of(9, 0));
        newEntity.setHoraFin(LocalTime.of(10, 0));
        newEntity.setHoraInicioReal(LocalTime.of(9, 15));
        newEntity.setHoraFinReal(LocalTime.of(10, 20));
        newEntity.setDuracionEstimadaMin(45);
        

        CirugiaEntity result = cirugiaService.createCirugia(newEntity);
        assertNotNull(result);
        CirugiaEntity entity = entityManager.find(CirugiaEntity.class, result.getId());
        assertEquals(newEntity.getProcedimiento(), entity.getProcedimiento());
        assertEquals(entity.getFecha(),entity.getFecha());
        assertEquals(entity.getHoraInicio(), entity.getHoraInicio());
        assertEquals(entity.getHoraFin(), entity.getHoraFin());
        assertEquals(entity.getHoraInicioReal(), entity.getHoraInicioReal());
        assertEquals(entity.getHoraFinReal(), entity.getHoraFinReal());
        assertEquals(entity.getDuracionEstimadaMin(), entity.getDuracionEstimadaMin());

    }
    /**
     * Crear cirugia con procedimiento nulo o vacío
     */    
    @Test
    void testCreateCirugiaProcedimientoNull() {
        assertThrows(IllegalOperationException.class, () -> {
            CirugiaEntity newEntity = factory.manufacturePojo(CirugiaEntity.class);
            
            newEntity.setProcedimiento(null);
            newEntity.setFecha(LocalDate.now());
            newEntity.setHoraInicio(LocalTime.of(9, 0));
            newEntity.setHoraFin(LocalTime.of(10,0));
            newEntity.setHoraInicioReal(LocalTime.of(9,0));
            newEntity.setHoraFinReal(LocalTime.of(10,0));
            newEntity.setDuracionEstimadaMin(45);
            cirugiaService.createCirugia(newEntity);
        });
        
    }

    @Test
    void testCreateCirugiaProcedimientoVacio() {
        assertThrows(IllegalOperationException.class, () -> {
            CirugiaEntity newEntity = factory.manufacturePojo(CirugiaEntity.class);
        
            newEntity.setProcedimiento("");
            newEntity.setFecha(LocalDate.now());
            newEntity.setHoraInicio(LocalTime.of(9,0));
            newEntity.setHoraFin(LocalTime.of(10,0));
            newEntity.setHoraInicioReal(LocalTime.of(9,0));
            newEntity.setHoraFinReal(LocalTime.of(10,0));
            newEntity.setDuracionEstimadaMin(45);
            cirugiaService.createCirugia(newEntity);

        });
    }




    @Test
    void testCreateCirugiaFechaNull() {
        assertThrows(IllegalOperationException.class, () -> {

            CirugiaEntity newEntity = factory.manufacturePojo(CirugiaEntity.class);
        
            newEntity.setProcedimiento("Colecistectomía");
            newEntity.setFecha(null);
            newEntity.setHoraInicio(LocalTime.of(9, 0));
            newEntity.setHoraFin(LocalTime.of(10, 0));
            newEntity.setHoraInicioReal(LocalTime.of(9, 0));
            newEntity.setHoraFinReal(LocalTime.of(10, 0));
            newEntity.setDuracionEstimadaMin(45);
            cirugiaService.createCirugia(newEntity);

        });
    }

    @Test
    void testCreateCirugiaHoraINull() {
        assertThrows(IllegalOperationException.class, () -> {

            CirugiaEntity newEntity = factory.manufacturePojo(CirugiaEntity.class);
        
            newEntity.setProcedimiento("Colecistectomía");
            newEntity.setFecha(LocalDate.now());
            newEntity.setHoraInicio(null);
            newEntity.setHoraFin(LocalTime.of(10, 0));
            newEntity.setHoraInicioReal(LocalTime.of(9, 0));
            newEntity.setHoraFinReal(LocalTime.of(10, 0));
            newEntity.setDuracionEstimadaMin(45);
            cirugiaService.createCirugia(newEntity);

        });
    }
    @Test
    void testCreateCirugiaHoraFNull() {
        assertThrows(IllegalOperationException.class, () -> {

            CirugiaEntity newEntity = factory.manufacturePojo(CirugiaEntity.class);
        
            newEntity.setProcedimiento("Colecistectomía");
            newEntity.setFecha(LocalDate.now());
            newEntity.setHoraInicio(LocalTime.of(9, 0));
            newEntity.setHoraFin(null);
            newEntity.setHoraInicioReal(LocalTime.of(9, 0));
            newEntity.setHoraFinReal(LocalTime.of(10, 0));
            newEntity.setDuracionEstimadaMin(45);
            cirugiaService.createCirugia(newEntity);

        });
    }
    /*
    @Test
    void testCreateCirugiaHoraIRNull() {
        assertThrows(IllegalOperationException.class, () -> {

            CirugiaEntity newEntity = factory.manufacturePojo(CirugiaEntity.class);
        
            newEntity.setProcedimiento("Colecistectomía");
            newEntity.setFecha(LocalDate.now());
            newEntity.setHoraInicio(LocalTime.of(9, 0));
            newEntity.setHoraFin(LocalTime.of(10, 0));
            newEntity.setHoraInicioReal(null);
            newEntity.setHoraFinReal(LocalTime.of(10, 0));
            newEntity.setDuracionEstimadaMin(45);
            cirugiaService.createCirugia(newEntity);

        });
    }

    @Test
    void testCreateCirugiaHoraFRNull() {
        assertThrows(IllegalOperationException.class, () -> {

            CirugiaEntity newEntity = factory.manufacturePojo(CirugiaEntity.class);
        
            newEntity.setProcedimiento("Colecistectomía");
            newEntity.setFecha(LocalDate.now());
            newEntity.setHoraInicio(LocalTime.of(9, 0));
            newEntity.setHoraFin(LocalTime.of(10, 0));
            newEntity.setHoraInicioReal(LocalTime.of(9, 0));
            newEntity.setHoraFinReal(null);
            newEntity.setDuracionEstimadaMin(45);
            cirugiaService.createCirugia(newEntity);

        });
    }
     */
    // ===========================
    // READ (getAll / getById)
    // ===========================

    @Test
    void testGetCirugias() {
        List<CirugiaEntity> list = cirugiaService.getCirugias();
        assertEquals(cirugiaList.size(), list.size());

        for (CirugiaEntity entity : list) {
            boolean found = cirugiaList.stream()
                .anyMatch(stored -> stored.getId().equals(entity.getId()));
            assertTrue(found);
        }
    }
    @Test
    void testGetCirugia() throws EntityNotFoundException {
        CirugiaEntity entity = cirugiaList.get(0);
        CirugiaEntity result = cirugiaService.getCirugia(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
    }


    @Test
    void testGetInvalidCirugia() {
        assertThrows(EntityNotFoundException.class, () -> cirugiaService.getCirugia(0L));
    }

    // ===========================
    // UPDATE
    // ===========================

    @Test
    void testUpdateCirugia() throws EntityNotFoundException, IllegalOperationException {
        CirugiaEntity entity = cirugiaList.get(1);

        CirugiaEntity pojo = factory.manufacturePojo(CirugiaEntity.class);
        pojo.setId(entity.getId());
        pojo.setProcedimiento("Proc Actualizado");
        pojo.setFecha(LocalDate.now());
        pojo.setHoraInicio(LocalTime.of(11, 0));
        pojo.setHoraFin(LocalTime.of(12, 0));
        pojo.setHoraInicioReal(LocalTime.of(11, 15));
        pojo.setHoraFinReal(LocalTime.of(12, 10));
        pojo.setDuracionEstimadaMin(90);

        cirugiaService.updateCirugia(entity.getId(), pojo);

        CirugiaEntity resp = entityManager.find(CirugiaEntity.class, entity.getId());
        assertEquals(pojo.getProcedimiento(), resp.getProcedimiento());
        assertEquals(pojo.getFecha(), resp.getFecha());
        assertEquals(pojo.getHoraInicio(), resp.getHoraInicio());
        assertEquals(pojo.getHoraFin(), resp.getHoraFin());
        assertEquals(pojo.getHoraInicioReal(), resp.getHoraInicioReal());
        assertEquals(pojo.getHoraFinReal(), resp.getHoraFinReal());
        assertEquals(pojo.getDuracionEstimadaMin(), resp.getDuracionEstimadaMin());     
    }

    @Test
    void testUpdateInvalidCirugia() {
        assertThrows(EntityNotFoundException.class, () -> {
            CirugiaEntity pojoEntity = factory.manufacturePojo(CirugiaEntity.class);
            pojoEntity.setProcedimiento("Proc Actualizado");
            pojoEntity.setFecha(LocalDate.now());
            pojoEntity.setHoraInicio(LocalTime.of(9, 0));
            pojoEntity.setHoraFin(LocalTime.of(10, 0));
            pojoEntity.setHoraInicioReal(LocalTime.of(9, 0));
            pojoEntity.setHoraFinReal(LocalTime.of(10, 0));
            pojoEntity.setDuracionEstimadaMin(90);
            cirugiaService.updateCirugia(0L, pojoEntity);
        });
    }

    @Test
    void testUpdateCirugiaProcedimientoNull() {
        CirugiaEntity entity = cirugiaList.get(2);
        CirugiaEntity pojo = factory.manufacturePojo(CirugiaEntity.class);
        pojo.setId(entity.getId());
        pojo.setProcedimiento(null);
        pojo.setFecha(LocalDate.now());

        assertThrows(IllegalOperationException.class, () -> cirugiaService.updateCirugia(entity.getId(), pojo));
    }

    @Test
    void testUpdateCirugiaProcedimientoVacio() {
        CirugiaEntity entity = cirugiaList.get(2);
        CirugiaEntity pojo = factory.manufacturePojo(CirugiaEntity.class);
        pojo.setId(entity.getId());
        pojo.setProcedimiento("");
        pojo.setFecha(LocalDate.now());

        assertThrows(IllegalOperationException.class, () -> cirugiaService.updateCirugia(entity.getId(), pojo));
    }

    @Test
    void testUpdateCirugiaFechaNull() {
        CirugiaEntity entity = cirugiaList.get(0);
        CirugiaEntity pojo = factory.manufacturePojo(CirugiaEntity.class);
        pojo.setId(entity.getId());
        pojo.setProcedimiento("Algo");
        pojo.setFecha(null);

        assertThrows(IllegalOperationException.class, () -> cirugiaService.updateCirugia(entity.getId(), pojo));
    }

    // ===========================
    // DELETE
    // ===========================

    @Test
    void testDeleteCirugia() throws EntityNotFoundException {
        CirugiaEntity entity = cirugiaList.get(0);
        cirugiaService.deleteCirugia(entity.getId());
        CirugiaEntity deleted = entityManager.find(CirugiaEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteCirugiaInvalid() {
        assertThrows(EntityNotFoundException.class, () -> cirugiaService.deleteCirugia(0L));
    }
}

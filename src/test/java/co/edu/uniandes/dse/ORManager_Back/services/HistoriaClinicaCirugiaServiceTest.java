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

import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(HistoriaClinicaCirugiaService.class) // asegura el bean del servicio
class HistoriaClinicaCirugiaServiceTest {

    @Autowired
    private HistoriaClinicaCirugiaService service;

    @Autowired
    private TestEntityManager entityManager;

    private final PodamFactory factory = new PodamFactoryImpl();

    private final List<HistoriaClinicaEntity> historiaList = new ArrayList<>();
    private final List<CirugiaEntity> cirugiaList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("DELETE FROM HistoriaClinicaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM CirugiaEntity").executeUpdate();
    }

    private void insertData() {
        // 1) Cirugías
        for (int i = 0; i < 3; i++) {
            CirugiaEntity c = factory.manufacturePojo(CirugiaEntity.class);
            c.setId(null);
            entityManager.persist(c);
            cirugiaList.add(c);
        }

        // 2) Historias clínicas (todas sin cirugía inicialmente)
        for (int i = 0; i < 3; i++) {
            HistoriaClinicaEntity h = factory.manufacturePojo(HistoriaClinicaEntity.class);
            h.setId(null);
            h.setCirugia(null); // neutraliza lo que Podam pudiera poner
            entityManager.persist(h);
            historiaList.add(h);
        }

        // 3) Solo la #0 con cirugía para que testGetCirugia pase
        historiaList.get(0).setCirugia(cirugiaList.get(0));

        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void testAddCirugia() throws EntityNotFoundException {
        HistoriaClinicaEntity historia = historiaList.get(0);
        CirugiaEntity cirugia = cirugiaList.get(0);

        CirugiaEntity result = service.addCirugia(historia.getId(), cirugia.getId());
        assertNotNull(result);
        assertEquals(cirugia.getId(), result.getId());

        HistoriaClinicaEntity updated = entityManager.find(HistoriaClinicaEntity.class, historia.getId());
        assertNotNull(updated.getCirugia());
        assertEquals(cirugia.getId(), updated.getCirugia().getId());
    }

    @Test
    void testAddCirugia_HistoriaNotFound() {
        CirugiaEntity cirugia = cirugiaList.get(0);
        assertThrows(EntityNotFoundException.class, () -> service.addCirugia(999L, cirugia.getId()));
    }

    @Test
    void testAddCirugia_CirugiaNotFound() {
        HistoriaClinicaEntity historia = historiaList.get(0);
        assertThrows(EntityNotFoundException.class, () -> service.addCirugia(historia.getId(), 999L));
    }

    @Test
    void testGetCirugia() throws EntityNotFoundException {
        HistoriaClinicaEntity historia = historiaList.get(0);
        CirugiaEntity cirugia = historia.getCirugia();

        CirugiaEntity result = service.getCirugia(historia.getId());
        assertNotNull(result);
        assertEquals(cirugia.getId(), result.getId());
    }

    /**
     * @Test
    void testGetCirugia_CirugiaNotFound() {
        Long id = historiaList.get(1).getId();
        // reatacha y asegura que quede sin cirugía
        HistoriaClinicaEntity managed = entityManager.find(HistoriaClinicaEntity.class, id);
        managed.setCirugia(null);
        entityManager.flush();

        assertThrows(EntityNotFoundException.class, () -> service.getCirugia(id));
    }
*/
    @Test
    void testReplaceCirugia() throws EntityNotFoundException {
        HistoriaClinicaEntity historia = historiaList.get(0);
        CirugiaEntity nuevo = cirugiaList.get(2);

        CirugiaEntity result = service.replaceCirugia(historia.getId(), nuevo.getId());
        assertNotNull(result);
        assertEquals(nuevo.getId(), result.getId());

        HistoriaClinicaEntity db = entityManager.find(HistoriaClinicaEntity.class, historia.getId());
        assertEquals(nuevo.getId(), db.getCirugia().getId());
    }

    @Test
    void testReplaceCirugia_HistoriaNotFound() {
        CirugiaEntity nuevo = cirugiaList.get(2);
        assertThrows(EntityNotFoundException.class, () -> service.replaceCirugia(999L, nuevo.getId()));
    }

    @Test
    void testReplaceCirugia_CirugiaNotFound() {
        HistoriaClinicaEntity historia = historiaList.get(0);
        assertThrows(EntityNotFoundException.class, () -> service.replaceCirugia(historia.getId(), 0L));
    }

    @Test
    void testRemoveCirugia() throws EntityNotFoundException {
        HistoriaClinicaEntity historia = historiaList.get(0);

        service.removeCirugia(historia.getId());

        HistoriaClinicaEntity db = entityManager.find(HistoriaClinicaEntity.class, historia.getId());
        assertNull(db.getCirugia());
    }

    @Test
    void testRemoveCirugia_HistoriaNotFound() {
        assertThrows(EntityNotFoundException.class, () -> service.removeCirugia(999L));
    }
}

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

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity.TipoTurno;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(TurnoCirugiaService.class)
class TurnoCirugiaServiceTest {

    @Autowired
    private TurnoCirugiaService turnoCirugiaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private TurnoEntity turno;
    private List<CirugiaEntity> cirugiaList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from TurnoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from CirugiaEntity").executeUpdate();
    }

    private void insertData() {
        turno = factory.manufacturePojo(TurnoEntity.class);
        turno.setTipoTurno(TipoTurno.ACTIVO);
        turno.setCirugias(new ArrayList<>());
        entityManager.persist(turno);

        for (int i = 0; i < 3; i++) {
            CirugiaEntity cirugia = factory.manufacturePojo(CirugiaEntity.class);
            entityManager.persist(cirugia);
            cirugiaList.add(cirugia);
        }
    }

    @Test
    void testAddCirugia() throws EntityNotFoundException, IllegalOperationException {
        CirugiaEntity newCirugia = factory.manufacturePojo(CirugiaEntity.class);
        turno.setTipoTurno(TipoTurno.ACTIVO);
        entityManager.persist(newCirugia);

        CirugiaEntity added = turnoCirugiaService.addCirugia(turno.getId(), newCirugia.getId());

        assertNotNull(added);
        assertEquals(newCirugia.getId(), added.getId());
        assertTrue(turno.getCirugias().contains(added));
        assertTrue(added.getTurnos().contains(turno));
    }

    @Test
    void testAddCirugiaInvalidTurno() {
        assertThrows(EntityNotFoundException.class, () -> {
            CirugiaEntity newCirugia = factory.manufacturePojo(CirugiaEntity.class);
            entityManager.persist(newCirugia);
            turnoCirugiaService.addCirugia(0L, newCirugia.getId());
        });
    }

    @Test
    void testAddInvalidCirugia() {
        assertThrows(EntityNotFoundException.class, () -> {
            turnoCirugiaService.addCirugia(turno.getId(), 0L);
        });
    }

    @Test
    void testGetCirugias() throws EntityNotFoundException, IllegalOperationException {
        for (CirugiaEntity c : cirugiaList) {
            turno.setTipoTurno(TipoTurno.ACTIVO);
            entityManager.persist(c);
            turnoCirugiaService.addCirugia(turno.getId(), c.getId());
        }

        List<CirugiaEntity> cirugias = turnoCirugiaService.getCirugias(turno.getId());
        assertEquals(cirugiaList.size(), cirugias.size());
        for (CirugiaEntity c : cirugiaList) {
            assertTrue(cirugias.contains(c));
        }
    }

    @Test
    void testGetCirugiasInvalidTurno() {
        assertThrows(EntityNotFoundException.class, () -> {
            turnoCirugiaService.getCirugias(0L);
        });
    }

    @Test
    void testGetCirugia() throws EntityNotFoundException, IllegalOperationException {
        CirugiaEntity c = cirugiaList.get(0);
        turno.setTipoTurno(TipoTurno.ACTIVO);
        entityManager.persist(c);
        turnoCirugiaService.addCirugia(turno.getId(), c.getId());

        CirugiaEntity result = turnoCirugiaService.getCirugia(turno.getId(), c.getId());
        assertNotNull(result);
        assertEquals(c.getId(), result.getId());
    }

    @Test
    void testGetCirugiaNotAssociated() {
        CirugiaEntity c = cirugiaList.get(0);
        assertThrows(IllegalOperationException.class, () -> {
            turnoCirugiaService.getCirugia(turno.getId(), c.getId());
        });
    }

    @Test
    void testReplaceCirugias() throws EntityNotFoundException, IllegalOperationException {
        List<CirugiaEntity> nuevaLista = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            CirugiaEntity c = factory.manufacturePojo(CirugiaEntity.class);
            entityManager.persist(c);
            nuevaLista.add(c);
        }

        List<CirugiaEntity> replaced = turnoCirugiaService.replaceCirugias(turno.getId(), nuevaLista);

        assertEquals(nuevaLista.size(), replaced.size());
        for (CirugiaEntity c : nuevaLista) {
            assertTrue(replaced.contains(c));
        }
    }

    @Test
    void testRemoveCirugia() throws EntityNotFoundException, IllegalOperationException {
        CirugiaEntity c = cirugiaList.get(0);
        turno.setTipoTurno(TipoTurno.ACTIVO);
        entityManager.persist(c);
        turnoCirugiaService.addCirugia(turno.getId(), c.getId());

        turnoCirugiaService.removeCirugia(turno.getId(), c.getId());

        assertFalse(turno.getCirugias().contains(c));
        assertFalse(c.getTurnos().contains(turno));
    }

    @Test
    void testRemoveCirugiaInvalidTurno() {
        CirugiaEntity c = cirugiaList.get(0);
        assertThrows(EntityNotFoundException.class, () -> {
            turnoCirugiaService.removeCirugia(0L, c.getId());
        });
    }

    @Test
    void testRemoveInvalidCirugia() {
        assertThrows(EntityNotFoundException.class, () -> {
            turnoCirugiaService.removeCirugia(turno.getId(), 0L);
        });
    }
}

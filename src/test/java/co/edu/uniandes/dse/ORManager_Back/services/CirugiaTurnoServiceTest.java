package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity.TipoTurno;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(CirugiaTurnoService.class)
class CirugiaTurnoServiceTest {

    @Autowired
    private CirugiaTurnoService cirugiaTurnoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private CirugiaEntity cirugia;
    private List<TurnoEntity> turnoList = new ArrayList<>();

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
        cirugia = factory.manufacturePojo(CirugiaEntity.class);
        entityManager.persist(cirugia);

        for (int i = 0; i < 3; i++) {
            TurnoEntity turno = factory.manufacturePojo(TurnoEntity.class);
            turno.setTipoTurno(TipoTurno.CIRUGIA);
            entityManager.persist(turno);
            turnoList.add(turno);
        }
    }


    @Test
    void testAddTurno() throws EntityNotFoundException, IllegalOperationException {
        TurnoEntity newTurno = factory.manufacturePojo(TurnoEntity.class);
        newTurno.setTipoTurno(TipoTurno.ACTIVO);
        entityManager.persist(newTurno);

        TurnoEntity added = cirugiaTurnoService.addTurno(cirugia.getId(), newTurno.getId());

        entityManager.refresh(cirugia);
        entityManager.refresh(newTurno);

        assertNotNull(added);
        assertEquals(newTurno.getId(), added.getId());
        assertTrue(cirugia.getTurnos().contains(added));
        assertTrue(added.getCirugias().contains(cirugia));
    }

    @Test
    void testAddTurnoInvalidCirugia() {
        TurnoEntity newTurno = factory.manufacturePojo(TurnoEntity.class);
        entityManager.persist(newTurno);

        assertThrows(EntityNotFoundException.class, () -> {
            cirugiaTurnoService.addTurno(0L, newTurno.getId());
        });
    }

    @Test
    void testAddInvalidTurno() {
        assertThrows(EntityNotFoundException.class, () -> {
            cirugiaTurnoService.addTurno(cirugia.getId(), 0L);
        });
    }

    @Test
    void testGetTurnos() throws EntityNotFoundException, IllegalOperationException {
        for (TurnoEntity t : turnoList) {
            cirugiaTurnoService.addTurno(cirugia.getId(), t.getId());
        }

        List<TurnoEntity> turnos = cirugiaTurnoService.getTurnos(cirugia.getId());
        assertEquals(turnoList.size(), turnos.size());
        for (TurnoEntity t : turnoList) {
            assertTrue(turnos.contains(t));
        }
    }

    @Test
    void testGetTurno() throws EntityNotFoundException, IllegalOperationException {
        TurnoEntity t = turnoList.get(0);
        cirugiaTurnoService.addTurno(cirugia.getId(), t.getId());

        TurnoEntity result = cirugiaTurnoService.getTurno(cirugia.getId(), t.getId());
        assertNotNull(result);
        assertEquals(t.getId(), result.getId());
    }

    @Test
    void testGetTurnoNotAssociated() {
        TurnoEntity t = turnoList.get(0);
        assertThrows(IllegalOperationException.class, () -> {
            cirugiaTurnoService.getTurno(cirugia.getId(), t.getId());
        });
    }

    @Test
    void testReplaceTurnos() throws EntityNotFoundException, IllegalOperationException {
        List<TurnoEntity> nuevaLista = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            TurnoEntity t = factory.manufacturePojo(TurnoEntity.class);
            t.setTipoTurno(TipoTurno.CIRUGIA);
            entityManager.persist(t);
            nuevaLista.add(t);
        }

        List<TurnoEntity> replaced = cirugiaTurnoService.replaceTurnos(cirugia.getId(), nuevaLista);

        assertEquals(nuevaLista.size(), replaced.size());
        for (TurnoEntity t : nuevaLista) {
            assertTrue(replaced.contains(t));
        }
    }

    @Test
    void testRemoveTurno() throws EntityNotFoundException, IllegalOperationException {
        TurnoEntity t = turnoList.get(0);
        cirugiaTurnoService.addTurno(cirugia.getId(), t.getId());

        cirugiaTurnoService.removeTurno(cirugia.getId(), t.getId());

        entityManager.refresh(cirugia);
        entityManager.refresh(t);

        assertFalse(cirugia.getTurnos().contains(t));
        assertFalse(t.getCirugias().contains(cirugia));
    }
}

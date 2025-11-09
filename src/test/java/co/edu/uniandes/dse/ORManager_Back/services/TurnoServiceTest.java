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

import co.edu.uniandes.dse.ORManager_Back.entities.TurnoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(TurnoService.class)
class TurnoServiceTest {

    @Autowired
    private TurnoService turnoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<TurnoEntity> turnoList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from TurnoEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            TurnoEntity entity = factory.manufacturePojo(TurnoEntity.class);
            entity.setInicioTurno(LocalDateTime.now().plusHours(i));
            entity.setFinTurno(LocalDateTime.now().plusHours(i + 4));

            entityManager.persist(entity);
            turnoList.add(entity);
        }
    }

    /**
     * Crear turno exitoso
     */
    @Test
    void testCreateTurno() throws IllegalOperationException {
        TurnoEntity newEntity = factory.manufacturePojo(TurnoEntity.class);
        newEntity.setInicioTurno(LocalDateTime.now().plusHours(1));
        newEntity.setFinTurno(LocalDateTime.now().plusHours(5));

        TurnoEntity result = turnoService.createTurno(newEntity);

        assertNotNull(result);
        TurnoEntity entity = entityManager.find(TurnoEntity.class, result.getId());
        assertEquals(newEntity.getInicioTurno(), entity.getInicioTurno());
        assertEquals(newEntity.getFinTurno(), entity.getFinTurno());
    }

    /**
     * Crear turno con inicio nulo
     */
    @Test
    void testCreateTurnoWithNullInicio() {
        assertThrows(IllegalOperationException.class, () -> {
            TurnoEntity newEntity = factory.manufacturePojo(TurnoEntity.class);
            newEntity.setInicioTurno(null);
            newEntity.setFinTurno(LocalDateTime.now().plusHours(3));
            turnoService.createTurno(newEntity);
        });
    }

    /**
     * Consultar todos los turnos
     */
    @Test
    void testGetTurnos() {
        List<TurnoEntity> list = turnoService.getTurnos();
        assertEquals(turnoList.size(), list.size());
        for (TurnoEntity entity : list) {
            boolean found = turnoList.stream()
                .anyMatch(stored -> stored.getId().equals(entity.getId()));
            assertTrue(found);
        }
    }

    /**
     * Consultar turno por id válido
     */
    @Test
    void testGetTurno() throws EntityNotFoundException {
        TurnoEntity entity = turnoList.get(0);
        TurnoEntity result = turnoService.getTurno(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
    }

    /**
     * Consultar turno por id inválido
     */
    @Test
    void testGetInvalidTurno() {
        assertThrows(EntityNotFoundException.class, () -> {
            turnoService.getTurno(0L);
        });
    }

    /**
     * Actualizar turno exitosamente
     */
    @Test
    void testUpdateTurno() throws EntityNotFoundException, IllegalOperationException {
        TurnoEntity entity = turnoList.get(0);
        TurnoEntity pojoEntity = factory.manufacturePojo(TurnoEntity.class);
        pojoEntity.setInicioTurno(LocalDateTime.now().plusHours(2));
        pojoEntity.setFinTurno(LocalDateTime.now().plusHours(6));

        turnoService.updateTurno(entity.getId(), pojoEntity);

        TurnoEntity resp = entityManager.find(TurnoEntity.class, entity.getId());
        assertEquals(pojoEntity.getInicioTurno(), resp.getInicioTurno());
        assertEquals(pojoEntity.getFinTurno(), resp.getFinTurno());
    }

    /**
     * Actualizar turno inexistente
     */
    @Test
    void testUpdateInvalidTurno() {
        assertThrows(EntityNotFoundException.class, () -> {
            TurnoEntity pojoEntity = factory.manufacturePojo(TurnoEntity.class);
            pojoEntity.setInicioTurno(LocalDateTime.now());
            pojoEntity.setFinTurno(LocalDateTime.now().plusHours(2));
            turnoService.updateTurno(0L, pojoEntity);
        });
    }

    /**
     * Eliminar turno existente
     */
    @Test
    void testDeleteTurno() throws EntityNotFoundException {
        TurnoEntity entity = turnoList.get(0);
        turnoService.deleteTurno(entity.getId());
        TurnoEntity deleted = entityManager.find(TurnoEntity.class, entity.getId());
        assertNull(deleted);
    }

    /**
     * Eliminar turno inexistente
     */
    @Test
    void testDeleteInvalidTurno() {
        assertThrows(EntityNotFoundException.class, () -> {
            turnoService.deleteTurno(0L);
        });
    }
}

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
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;

import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;


@DataJpaTest
@Transactional
@Import(PacienteService.class)
class PacienteServiceTest {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<PacienteEntity> pacienteList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager()
                .createQuery("delete from PacienteEntity")
                .executeUpdate();
        pacienteList.clear();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            PacienteEntity entity = factory.manufacturePojo(PacienteEntity.class);
            entity.setNombre("Paciente_" + i);
            entity.setContacto("contacto_" + i + "@mail.com");
            entityManager.persist(entity);
            pacienteList.add(entity);
        }
    }

    @Test
    void testCreatePaciente() throws IllegalOperationException {
        PacienteEntity newEntity = factory.manufacturePojo(PacienteEntity.class);
        newEntity.setNombre("Nuevo Paciente");
        newEntity.setContacto("nuevo@paciente.com");

        PacienteEntity result = pacienteService.createPaciente(newEntity);

        assertNotNull(result);
        PacienteEntity stored = entityManager.find(PacienteEntity.class, result.getId());
        assertNotNull(stored);
        assertEquals(newEntity.getNombre(), stored.getNombre());
        assertEquals(newEntity.getContacto(), stored.getContacto());
    }

    @Test
    void testCreatePacienteInvalidNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            PacienteEntity newEntity = factory.manufacturePojo(PacienteEntity.class);
            newEntity.setNombre("");
            newEntity.setContacto("c@mail.com");
            pacienteService.createPaciente(newEntity);
        });
    }

    @Test
    void testCreatePacienteInvalidContacto() {
        assertThrows(IllegalOperationException.class, () -> {
            PacienteEntity newEntity = factory.manufacturePojo(PacienteEntity.class);
            newEntity.setNombre("Valido");
            newEntity.setContacto("");
            pacienteService.createPaciente(newEntity);
        });
    }

    @Test
    void testGetPacientes() {
        List<PacienteEntity> list = pacienteService.getPacientes();
        assertEquals(pacienteList.size(), list.size());

        for (PacienteEntity e : list) {
            boolean found = pacienteList.stream().anyMatch(p -> p.getId().equals(e.getId()));
            assertTrue(found);
        }
    }

    @Test
    void testGetPaciente() throws EntityNotFoundException {
        PacienteEntity entity = pacienteList.get(0);
        PacienteEntity result = pacienteService.getPaciente(entity.getId());

        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
        assertEquals(entity.getNombre(), result.getNombre());
        assertEquals(entity.getContacto(), result.getContacto());
    }

    @Test
    void testGetPacienteInexistente() {
        assertThrows(EntityNotFoundException.class, () -> pacienteService.getPaciente(0L));
    }

    @Test
    void testUpdatePaciente() throws EntityNotFoundException, IllegalOperationException {
    PacienteEntity base = pacienteList.get(0);

    PacienteEntity pojo = new PacienteEntity();
    pojo.setNombre("Actualizado");
    pojo.setContacto("act@paciente.com");
    pojo.setNoHistoria("NH-123");

    PacienteEntity updated = pacienteService.updatePaciente(base.getId(), pojo);

    PacienteEntity stored = entityManager.find(PacienteEntity.class, base.getId());
    assertNotNull(stored);
    assertEquals("Actualizado", stored.getNombre());
    assertEquals("act@paciente.com", stored.getContacto());
    assertEquals("NH-123", stored.getNoHistoria());
    assertEquals(updated.getId(), stored.getId());
}


    @Test
    void testUpdatePacienteInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            PacienteEntity pojo = factory.manufacturePojo(PacienteEntity.class);
            pojo.setNombre("N");
            pojo.setContacto("c@mail.com");
            pacienteService.updatePaciente(0L, pojo);
        });
    }

    @Test
    void testUpdatePacienteNombreInvalido() {
        assertThrows(IllegalOperationException.class, () -> {
            PacienteEntity base = pacienteList.get(0);
            PacienteEntity pojo = factory.manufacturePojo(PacienteEntity.class);
            pojo.setNombre("");
            pojo.setContacto("c@mail.com");
            pacienteService.updatePaciente(base.getId(), pojo);
        });
    }

    @Test
    void testUpdatePacienteContactoInvalido() {
        assertThrows(IllegalOperationException.class, () -> {
            PacienteEntity base = pacienteList.get(0);
            PacienteEntity pojo = factory.manufacturePojo(PacienteEntity.class);
            pojo.setNombre("Valido");
            pojo.setContacto("");
            pacienteService.updatePaciente(base.getId(), pojo);
        });
    }

    @Test
    void testDeletePaciente() throws EntityNotFoundException {
        PacienteEntity entity = pacienteList.get(0);
        pacienteService.deletePaciente(entity.getId());
        PacienteEntity deleted = entityManager.find(PacienteEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeletePacienteInexistente() {
        assertThrows(EntityNotFoundException.class, () -> pacienteService.deletePaciente(0L));
    }
}

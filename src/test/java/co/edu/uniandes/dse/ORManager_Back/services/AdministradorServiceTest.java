package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.AdministradorEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(AdministradorService.class)
class AdministradorServiceTest {

    @Autowired
    private AdministradorService administradorService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<AdministradorEntity> adminList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from AdministradorEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            AdministradorEntity entity = factory.manufacturePojo(AdministradorEntity.class);
            // Validaciones mínimas
            entity.setNombre("Admin_" + i);
            entity.setContacto("contacto_" + i + "@mail.com");
            entityManager.persist(entity);
            adminList.add(entity);
        }
    }

    @Test
    void testCreateAdministrador() throws IllegalOperationException {
        AdministradorEntity newEntity = factory.manufacturePojo(AdministradorEntity.class);
        newEntity.setNombre("Nuevo Admin");
        newEntity.setContacto("nuevo@admin.com");

        AdministradorEntity result = administradorService.createAdministrador(newEntity);

        assertNotNull(result);
        AdministradorEntity stored = entityManager.find(AdministradorEntity.class, result.getId());
        assertEquals(newEntity.getNombre(), stored.getNombre());
        assertEquals(newEntity.getContacto(), stored.getContacto());
    }

    @Test
    void testCreateAdministradorInvalidNombre() {
        assertThrows(IllegalOperationException.class, () -> {
            AdministradorEntity newEntity = factory.manufacturePojo(AdministradorEntity.class);
            newEntity.setNombre("");
            newEntity.setContacto("c@mail.com");
            administradorService.createAdministrador(newEntity);
        });
    }

    @Test
    void testCreateAdministradorInvalidContacto() {
        assertThrows(IllegalOperationException.class, () -> {
            AdministradorEntity newEntity = factory.manufacturePojo(AdministradorEntity.class);
            newEntity.setNombre("Valido");
            newEntity.setContacto("");
            administradorService.createAdministrador(newEntity);
        });
    }

    @Test
    void testGetAdministradores() {
        List<AdministradorEntity> list = administradorService.getAdministradores();
        assertEquals(adminList.size(), list.size());
        for (AdministradorEntity e : list) {
            boolean found = adminList.stream().anyMatch(a -> a.getId().equals(e.getId()));
            assertTrue(found);
        }
    }

    @Test
    void testGetAdministrador() throws EntityNotFoundException {
        AdministradorEntity entity = adminList.get(0);
        AdministradorEntity result = administradorService.getAdministrador(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
        assertEquals(entity.getNombre(), result.getNombre());
    }

    @Test
    void testGetAdministradorInexistente() {
        assertThrows(EntityNotFoundException.class, () -> administradorService.getAdministrador(0L));
    }

    @Test
    void testUpdateAdministrador() throws EntityNotFoundException, IllegalOperationException {
        AdministradorEntity base = adminList.get(0);
        AdministradorEntity pojo = factory.manufacturePojo(AdministradorEntity.class);
        pojo.setNombre("Actualizado");
        pojo.setContacto("act@admin.com");

        AdministradorEntity updated = administradorService.updateAdministrador(base.getId(), pojo);

        AdministradorEntity stored = entityManager.find(AdministradorEntity.class, base.getId());
        assertEquals(updated.getId(), stored.getId());
        assertEquals("Actualizado", stored.getNombre());
        assertEquals("act@admin.com", stored.getContacto());
    }

    @Test
    void testUpdateAdministradorInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            AdministradorEntity pojo = factory.manufacturePojo(AdministradorEntity.class);
            pojo.setNombre("N");
            pojo.setContacto("c@mail.com");
            administradorService.updateAdministrador(0L, pojo);
        });
    }

    @Test
    void testUpdateAdministradorNombreInvalido() {
        assertThrows(IllegalOperationException.class, () -> {
            AdministradorEntity base = adminList.get(0);
            AdministradorEntity pojo = factory.manufacturePojo(AdministradorEntity.class);
            pojo.setNombre("");
            pojo.setContacto("c@mail.com");
            administradorService.updateAdministrador(base.getId(), pojo);
        });
    }

    @Test
    void testDeleteAdministrador() throws EntityNotFoundException {
        AdministradorEntity entity = adminList.get(0);
        administradorService.deleteAdministrador(entity.getId());
        AdministradorEntity deleted = entityManager.find(AdministradorEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteAdministradorInexistente() {
        assertThrows(EntityNotFoundException.class, () -> administradorService.deleteAdministrador(0L));
    }
}
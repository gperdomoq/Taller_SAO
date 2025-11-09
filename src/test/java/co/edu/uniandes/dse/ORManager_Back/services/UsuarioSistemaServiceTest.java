package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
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

import co.edu.uniandes.dse.ORManager_Back.entities.UsuarioSistemaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(UsuarioSistemaService.class)
public class UsuarioSistemaServiceTest {

    @Autowired
    private UsuarioSistemaService usuarioSistemaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<UsuarioSistemaEntity> usuarioList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from UsuarioSistemaEntity").executeUpdate();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            UsuarioSistemaEntity entity = factory.manufacturePojo(UsuarioSistemaEntity.class);
            entityManager.persist(entity);
            usuarioList.add(entity);
        }
    }

    /**
     * Crear usuario exitoso
     */
    @Test
    void testCreateUsuario() throws IllegalOperationException {
        UsuarioSistemaEntity newEntity = factory.manufacturePojo(UsuarioSistemaEntity.class);
        UsuarioSistemaEntity result = usuarioSistemaService.createUsuarioSistema(newEntity);

        assertNotNull(result);
        UsuarioSistemaEntity entity = entityManager.find(UsuarioSistemaEntity.class, result.getId());
        assertEquals(newEntity.getUsername(), entity.getUsername());
        assertEquals(newEntity.getHashPassword(), entity.getHashPassword());
        assertEquals(newEntity.getRol(), entity.getRol());
    }

    /**
     * Crear usuario con username nulo
     */
    @Test
    void testCreateUsuarioWithNullUsername() {
        assertThrows(IllegalOperationException.class, () -> {
            UsuarioSistemaEntity newEntity = factory.manufacturePojo(UsuarioSistemaEntity.class);
            newEntity.setUsername(null);
            usuarioSistemaService.createUsuarioSistema(newEntity);
        });
    }

    /**
     * Consultar todos los usuarios
     */
    @Test
    void testGetUsuarios() {
        List<UsuarioSistemaEntity> list = usuarioSistemaService.getUsuariosSistema();
        assertEquals(usuarioList.size(), list.size());
        for (UsuarioSistemaEntity entity : list) {
            boolean found = usuarioList.stream()
                .anyMatch(stored -> stored.getId().equals(entity.getId()));
            assertTrue(found);
        }
    }

    /**
     * Consultar usuario por id válido
     */
    @Test
    void testGetUsuario() throws EntityNotFoundException {
        UsuarioSistemaEntity entity = usuarioList.get(0);
        UsuarioSistemaEntity result = usuarioSistemaService.getUsuarioSistema(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
    }

    /**
     * Consultar usuario por id inválido
     */
    @Test
    void testGetInvalidUsuario() {
        assertThrows(EntityNotFoundException.class, () -> {
            usuarioSistemaService.getUsuarioSistema(0L);
        });
    }

    /**
     * Actualizar usuario exitosamente
     */
    @Test
    void testUpdateUsuario() throws EntityNotFoundException, IllegalOperationException {
        UsuarioSistemaEntity entity = usuarioList.get(0);
        UsuarioSistemaEntity pojoEntity = factory.manufacturePojo(UsuarioSistemaEntity.class);

        usuarioSistemaService.updateUsuarioSistema(entity.getId(), pojoEntity);

        UsuarioSistemaEntity resp = entityManager.find(UsuarioSistemaEntity.class, entity.getId());
        assertEquals(pojoEntity.getUsername(), resp.getUsername());
        assertEquals(pojoEntity.getHashPassword(), resp.getHashPassword());
        assertEquals(pojoEntity.getRol(), resp.getRol());
    }

    /**
     * Actualizar usuario inexistente
     */
    @Test
    void testUpdateInvalidUsuario() {
        assertThrows(EntityNotFoundException.class, () -> {
            UsuarioSistemaEntity pojoEntity = factory.manufacturePojo(UsuarioSistemaEntity.class);
            usuarioSistemaService.updateUsuarioSistema(0L, pojoEntity);
        });
    }

    /**
     * Eliminar usuario existente
     */
    @Test
    void testDeleteUsuario() throws EntityNotFoundException {
        UsuarioSistemaEntity entity = usuarioList.get(0);
        usuarioSistemaService.deleteUsuarioSistema(entity.getId());
        UsuarioSistemaEntity deleted = entityManager.find(UsuarioSistemaEntity.class, entity.getId());
        assertNull(deleted);
    }

    /**
     * Eliminar usuario inexistente
     */
    @Test
    void testDeleteInvalidUsuario() {
        assertThrows(EntityNotFoundException.class, () -> {
            usuarioSistemaService.deleteUsuarioSistema(0L);
        });
    }
}

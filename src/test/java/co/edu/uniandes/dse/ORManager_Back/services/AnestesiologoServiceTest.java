package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.AnestesiologoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import jakarta.transaction.Transactional;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(AnestesiologoService.class)
public class AnestesiologoServiceTest {

    @Autowired
    private AnestesiologoService anestesiologoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private AnestesiologoEntity anestesiologo;

    @BeforeEach
    void setUp() {
        anestesiologo = factory.manufacturePojo(AnestesiologoEntity.class);
        anestesiologo.setNombre("Anestesiologo Test");
        entityManager.persist(anestesiologo);
    }

    @Test
    void testCreateAnestesiologo() throws IllegalOperationException {
        AnestesiologoEntity newAnestesiologo = factory.manufacturePojo(AnestesiologoEntity.class);
        newAnestesiologo.setNombre("Nuevo Anestesiologo");
        AnestesiologoEntity result = anestesiologoService.createAnestesiologo(newAnestesiologo);

        assertNotNull(result);
        assertEquals(newAnestesiologo.getNombre(), result.getNombre());
    }

    @Test
    void testCreateAnestesiologoWithNullName() {
        AnestesiologoEntity newAnestesiologo = factory.manufacturePojo(AnestesiologoEntity.class);
        newAnestesiologo.setNombre(null);

        assertThrows(IllegalOperationException.class, () -> {
            anestesiologoService.createAnestesiologo(newAnestesiologo);
        });
    }

    @Test
    void testGetAnestesiologos() {
        List<AnestesiologoEntity> anestesiologos = anestesiologoService.getAnestesiologos();
        assertNotNull(anestesiologos);
        assertEquals(1, anestesiologos.size());
    }

    @Test
    void testGetAnestesiologoById() throws EntityNotFoundException {
        AnestesiologoEntity result = anestesiologoService.getAnestesiologo(anestesiologo.getId());
        assertNotNull(result);
        assertEquals(anestesiologo.getNombre(), result.getNombre());
    }

    @Test
    void testGetAnestesiologoByInvalidId() {
        assertThrows(EntityNotFoundException.class, () -> {
            anestesiologoService.getAnestesiologo(999L);
        });
    }

    @Test
    void testUpdateAnestesiologo() throws EntityNotFoundException, IllegalOperationException {
        AnestesiologoEntity updatedAnestesiologo = factory.manufacturePojo(AnestesiologoEntity.class);
        updatedAnestesiologo.setNombre("Anestesiologo Actualizado");

        AnestesiologoEntity result = anestesiologoService.updateAnestesiologo(anestesiologo.getId(), updatedAnestesiologo);

        assertNotNull(result);
        assertEquals("Anestesiologo Actualizado", result.getNombre());
    }

    @Test
    void testDeleteAnestesiologo() throws EntityNotFoundException {
        anestesiologoService.deleteAnestesiologo(anestesiologo.getId());
        assertThrows(EntityNotFoundException.class, () -> {
            anestesiologoService.getAnestesiologo(anestesiologo.getId());
        });
    }
}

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

import co.edu.uniandes.dse.ORManager_Back.entities.DirectivoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(DirectivoService.class)
class DirectivoServiceTest {

    @Autowired
    private DirectivoService directivoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<DirectivoEntity> directivoList = new ArrayList<>();

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from DirectivoEntity").executeUpdate();
        directivoList.clear();
    }

    private void insertData() {
        for (int i = 0; i < 3; i++) {
            DirectivoEntity entity = factory.manufacturePojo(DirectivoEntity.class);
            entityManager.persist(entity);
            directivoList.add(entity);
        }
    }

    @Test
    void testCreateDirectivo() throws IllegalOperationException {
        DirectivoEntity newEntity = factory.manufacturePojo(DirectivoEntity.class);
        DirectivoEntity result = directivoService.createDirectivo(newEntity);

        assertNotNull(result);
        DirectivoEntity stored = entityManager.find(DirectivoEntity.class, result.getId());
        assertEquals(newEntity.getId(), stored.getId());
    }

    @Test
    void testGetDirectivos() {
        List<DirectivoEntity> list = directivoService.getDirectivos();
        assertEquals(directivoList.size(), list.size());
    }

    @Test
    void testGetDirectivo() throws EntityNotFoundException {
        DirectivoEntity entity = directivoList.get(0);
        DirectivoEntity result = directivoService.getDirectivo(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
    }

    @Test
    void testGetDirectivoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> directivoService.getDirectivo(0L));
    }

    @Test
    void testUpdateDirectivo() throws EntityNotFoundException, IllegalOperationException {
        DirectivoEntity base = directivoList.get(0);
        DirectivoEntity pojo = factory.manufacturePojo(DirectivoEntity.class);

        DirectivoEntity updated = directivoService.updateDirectivo(base.getId(), pojo);

        DirectivoEntity stored = entityManager.find(DirectivoEntity.class, base.getId());
        assertEquals(updated.getId(), stored.getId());
    }

    @Test
    void testUpdateDirectivoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            DirectivoEntity pojo = factory.manufacturePojo(DirectivoEntity.class);
            directivoService.updateDirectivo(0L, pojo);
        });
    }

    @Test
    void testDeleteDirectivo() throws EntityNotFoundException {
        DirectivoEntity entity = directivoList.get(0);
        directivoService.deleteDirectivo(entity.getId());
        DirectivoEntity deleted = entityManager.find(DirectivoEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteDirectivoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> directivoService.deleteDirectivo(0L));
    }
}


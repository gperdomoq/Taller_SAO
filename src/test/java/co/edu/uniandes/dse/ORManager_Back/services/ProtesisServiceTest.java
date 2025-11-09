package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.ProtesisEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.ProtesisRepository;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(ProtesisService.class)
class ProtesisServiceTest {

    @Autowired
    private ProtesisService protesisService;

    @Autowired
    private ProtesisRepository protesisRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private ProtesisEntity protesis;


    @BeforeEach
    void setUp() {
        protesisRepository.deleteAll();
        protesis = factory.manufacturePojo(ProtesisEntity.class);
        protesis = protesisRepository.save(protesis);
    }


    @Test
    void testCreateProtesis() {
        ProtesisEntity nueva = factory.manufacturePojo(ProtesisEntity.class);

        ProtesisEntity result = protesisService.createProtesis(nueva);
        assertNotNull(result);

        ProtesisEntity entity = protesisRepository.findById(result.getId()).get();
        assertEquals(nueva.getNombre(), entity.getNombre());
        assertEquals(nueva.getMaterial(), entity.getMaterial());
    }

    @Test
    void testGetProtesis() throws EntityNotFoundException {
        ProtesisEntity result = protesisService.getProtesis(protesis.getId());
        assertNotNull(result);
        assertEquals(protesis.getId(), result.getId());
    }

    @Test
    void testGetProtesisInexistente() {
        assertThrows(EntityNotFoundException.class, () -> protesisService.getProtesis(9999L));
    }

    @Test
    void testGetAllProtesis() {
        List<ProtesisEntity> list = protesisService.getProtesis();
        assertFalse(list.isEmpty());
        assertTrue(list.contains(protesis));
    }

    @Test
    void testUpdateProtesis() throws EntityNotFoundException {
        ProtesisEntity nuevaData = factory.manufacturePojo(ProtesisEntity.class);
        ProtesisEntity result = protesisService.updateProtesis(protesis.getId(), nuevaData);

        assertEquals(nuevaData.getNombre(), result.getNombre());
        assertEquals(nuevaData.getDimension(), result.getDimension());
    }

    @Test
    void testUpdateProtesisInexistente() {
        ProtesisEntity nuevaData = factory.manufacturePojo(ProtesisEntity.class);
        assertThrows(EntityNotFoundException.class, () -> protesisService.updateProtesis(8888L, nuevaData));
    }

    @Test
    void testDeleteProtesis() throws EntityNotFoundException {
        protesisService.deleteProtesis(protesis.getId());
        Optional<ProtesisEntity> deleted = protesisRepository.findById(protesis.getId());
        assertTrue(deleted.isEmpty());
    }

    @Test
    void testDeleteProtesisInexistente() {
        assertThrows(EntityNotFoundException.class, () -> protesisService.deleteProtesis(7777L));
    }
}
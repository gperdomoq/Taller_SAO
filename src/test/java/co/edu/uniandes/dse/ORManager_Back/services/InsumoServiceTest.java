package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.InsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.InsumoRepository;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(InsumoService.class)
class InsumoServiceTest {

    @Autowired
    private InsumoService insumoService;

    @Autowired
    private InsumoRepository insumoRepository;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<InsumoEntity> insumoList = new ArrayList<>();

    
    @BeforeEach
    void setUp() {
        // limpiar la base de datos
        insumoRepository.deleteAll();
        insumoList.clear();

        // crear datos de prueba
        for (int i = 0; i < 3; i++) {
            InsumoEntity insumo = factory.manufacturePojo(InsumoEntity.class);
            insumo = insumoRepository.save(insumo);
            insumoList.add(insumo);
        }
    }


    @Test
    void testCreateInsumo() {
        InsumoEntity nuevoInsumo = factory.manufacturePojo(InsumoEntity.class);
        InsumoEntity result = insumoService.createInsumo(nuevoInsumo);
        assertNotNull(result);
        InsumoEntity entity = insumoRepository.findById(result.getId()).get();
        assertEquals(nuevoInsumo.getNombre(), entity.getNombre());
    }

    @Test
    void testGetInsumos() {
        List<InsumoEntity> list = insumoService.getInsumos();
        assertEquals(insumoList.size(), list.size());
    }

    @Test
    void testGetInsumoValido() throws EntityNotFoundException {
        InsumoEntity insumo = insumoList.get(0);
        InsumoEntity result = insumoService.getInsumo(insumo.getId());

        assertNotNull(result);
        assertEquals(insumo.getId(), result.getId());
        assertEquals(insumo.getNombre(), result.getNombre());
    }

    @Test
    void testGetInsumoInvalido() {
        assertThrows(EntityNotFoundException.class, () -> {
            insumoService.getInsumo(0L);
        });
    }

    @Test
    void testUpdateInsumoValido() throws EntityNotFoundException {
        InsumoEntity insumo = insumoList.get(0);
        InsumoEntity nuevo = factory.manufacturePojo(InsumoEntity.class);

        InsumoEntity result = insumoService.updateInsumo(insumo.getId(), nuevo);

        assertNotNull(result);
        InsumoEntity entity = insumoRepository.findById(insumo.getId()).get();
        assertEquals(nuevo.getNombre(), entity.getNombre());
        assertEquals(nuevo.getUnidad(), entity.getUnidad());
    }

    @Test
    void testUpdateInsumoInvalido() {
        InsumoEntity nuevo = factory.manufacturePojo(InsumoEntity.class);
        assertThrows(EntityNotFoundException.class, () -> {
            insumoService.updateInsumo(0L, nuevo);
        });
    }

    @Test
    void testDeleteInsumoValido() throws EntityNotFoundException {
        InsumoEntity insumo = insumoList.get(0);
        insumoService.deleteInsumo(insumo.getId());
        Optional<InsumoEntity> deleted = insumoRepository.findById(insumo.getId());
        assertTrue(deleted.isEmpty());
    }

    @Test
    void testDeleteInsumoInvalido() {
        assertThrows(EntityNotFoundException.class, () -> {
            insumoService.deleteInsumo(0L);
        });
    }
}
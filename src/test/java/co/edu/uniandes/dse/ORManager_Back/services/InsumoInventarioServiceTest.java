package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.InsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.InsumoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.InventarioRepository;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(InsumoInventarioService.class)
class InsumoInventarioServiceTest {

    @Autowired
    private InsumoInventarioService insumoInventarioService;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private InsumoRepository insumoRepository;

    private PodamFactory factory = new PodamFactoryImpl();

    private InsumoEntity insumo;
    private InventarioEntity inventario;


    // Configuración inicial
    @BeforeEach
    void setUp() {
        insumoRepository.deleteAll();
        inventarioRepository.deleteAll();

        insumo = factory.manufacturePojo(InsumoEntity.class);
        insumoRepository.save(insumo);

        inventario = factory.manufacturePojo(InventarioEntity.class);
        inventarioRepository.save(inventario);
    }


    // Prueba para agregar un Inventario
    @Test
    void testAddInventario() throws EntityNotFoundException {
        InventarioEntity result = insumoInventarioService.addInventario(insumo.getId(), inventario.getId());

        assertNotNull(result);
        assertEquals(inventario.getId(), result.getId());
    }

    // Prueba para obtener un Inventario
    @Test
    void testGetInventario() throws EntityNotFoundException {
        insumo.setInventario(inventario);
        insumoRepository.save(insumo);

        InventarioEntity result = insumoInventarioService.getInventario(insumo.getId());

        assertNotNull(result);
        assertEquals(inventario.getId(), result.getId());
    }

    // Prueba para eliminar un Inventario
    @Test
    void testRemoveInventario() throws EntityNotFoundException {
        insumo.setInventario(inventario);
        insumoRepository.save(insumo);

        insumoInventarioService.removeInventario(insumo.getId());

        Optional<InsumoEntity> result = insumoRepository.findById(insumo.getId());
        assertTrue(result.isPresent());
        assertNull(result.get().getInventario());
    }
}
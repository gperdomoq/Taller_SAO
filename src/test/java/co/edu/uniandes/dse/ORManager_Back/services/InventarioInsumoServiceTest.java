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
import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.InsumoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.InventarioRepository;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(InventarioInsumoService.class)
class InventarioInsumoServiceTest {

    @Autowired
    private InventarioInsumoService inventarioInsumoService;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private InsumoRepository insumoRepository;

    private PodamFactory factory = new PodamFactoryImpl();

    private InventarioEntity inventario;
    private List<InsumoEntity> insumoList = new ArrayList<>();


    // Configuración inicial
    @BeforeEach
    void setUp() {
        insumoRepository.deleteAll();
        inventarioRepository.deleteAll();

        inventario = factory.manufacturePojo(InventarioEntity.class);
        inventarioRepository.save(inventario);

        for (int i = 0; i < 3; i++) {
            InsumoEntity insumo = factory.manufacturePojo(InsumoEntity.class);
            insumo.setInventario(inventario);
            insumoRepository.save(insumo);
            insumoList.add(insumo);
        }
        inventario.setInsumos(insumoList);
    }


    // Prueba para agregar un Insumo
    @Test
    void testAddInsumo() throws EntityNotFoundException {
        InsumoEntity newInsumo = factory.manufacturePojo(InsumoEntity.class);
        insumoRepository.save(newInsumo);

        InsumoEntity result = inventarioInsumoService.addInsumo(inventario.getId(), newInsumo.getId());

        assertNotNull(result);
        assertEquals(newInsumo.getId(), result.getId());
        assertEquals(inventario.getId(), result.getInventario().getId());
    }

    // Prueba para obtener los Insumos
    @Test
    void testGetInsumos() throws EntityNotFoundException {
        List<InsumoEntity> result = inventarioInsumoService.getInsumos(inventario.getId());

        assertEquals(insumoList.size(), result.size());
        assertTrue(result.contains(insumoList.get(0)));
    }

    // Prueba para reemplazar los Insumos
    @Test
    void testReplaceInsumos() throws EntityNotFoundException {
        List<InsumoEntity> newList = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            InsumoEntity insumo = factory.manufacturePojo(InsumoEntity.class);
            insumoRepository.save(insumo);
            newList.add(insumo);
        }

        List<InsumoEntity> result = inventarioInsumoService.replaceInsumos(inventario.getId(), newList);

        assertEquals(newList.size(), result.size());
        assertEquals(inventario.getId(), result.get(0).getInventario().getId());
    }

    // Prueba para eliminar un Insumo
    @Test
    void testRemoveInsumo() throws EntityNotFoundException {
        InsumoEntity insumo = insumoList.get(0);

        inventarioInsumoService.removeInsumo(inventario.getId(), insumo.getId());

        Optional<InsumoEntity> result = insumoRepository.findById(insumo.getId());
        assertTrue(result.isPresent());
        assertNull(result.get().getInventario());
    }
}
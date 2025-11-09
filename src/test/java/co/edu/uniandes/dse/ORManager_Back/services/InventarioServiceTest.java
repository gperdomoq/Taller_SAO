package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(InventarioService.class)
class InventarioServiceTest {

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private InventarioEntity inventario;


    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }


    private void clearData() {
        entityManager.getEntityManager()
            .createQuery("delete from InventarioEntity").executeUpdate();
    }

    private void insertData() {
        inventario = factory.manufacturePojo(InventarioEntity.class);
        inventario.setCantidadDisponible(50);
        inventario.setPuntoReposicion(10);
        entityManager.persist(inventario);
    }


    // Prueba la creacion de un inventario
    @Test
    void testCreateInventario() {
        InventarioEntity newInv = factory.manufacturePojo(InventarioEntity.class);
        newInv.setCantidadDisponible(100);
        newInv.setPuntoReposicion(20);

        InventarioEntity result = inventarioService.createInventario(newInv);

        assertNotNull(result);
        InventarioEntity stored = entityManager.find(InventarioEntity.class, result.getId());
        assertEquals(newInv.getCantidadDisponible(), stored.getCantidadDisponible());
        assertEquals(newInv.getPuntoReposicion(), stored.getPuntoReposicion());
    }

    // Prueba la obtencion de un inventario por id
    @Test
    void testGetInventario() throws EntityNotFoundException {
        InventarioEntity result = inventarioService.getInventario(inventario.getId());
        assertNotNull(result);
        assertEquals(inventario.getCantidadDisponible(), result.getCantidadDisponible());
    }

    // Prueba la obtencion de un inventario inexistente
    @Test
    void testGetInventarioInexistente() {
        assertThrows(EntityNotFoundException.class, () -> inventarioService.getInventario(0L));
    }

    // Prueba la actualizacion de un inventario
    @Test
    void testUpdateInventario() throws EntityNotFoundException {

    InventarioEntity inventarioo = factory.manufacturePojo(InventarioEntity.class);
    inventarioo.setCantidadDisponible(50);
    entityManager.persist(inventarioo);
    InventarioEntity updated = new InventarioEntity();
    updated.setCantidadDisponible(200);
    InventarioEntity result = inventarioService.updateInventario(inventarioo.getId(), updated);
    InventarioEntity stored = entityManager.find(InventarioEntity.class, inventarioo.getId());
    assertEquals(200, stored.getCantidadDisponible());
    assertEquals(200, result.getCantidadDisponible());
    }

    // Prueba la actualizacion de un inventario inexistente
    @Test
    void testDeleteInventario() throws EntityNotFoundException {
        inventarioService.deleteInventario(inventario.getId());
        InventarioEntity deleted = entityManager.find(InventarioEntity.class, inventario.getId());
        assertNull(deleted);
    }
    // Prueba la eliminacion de un inventario inexistente
    @Test
    void testDeleteInventarioInexistente() {
        assertThrows(EntityNotFoundException.class, () -> inventarioService.deleteInventario(0L));
    }
}
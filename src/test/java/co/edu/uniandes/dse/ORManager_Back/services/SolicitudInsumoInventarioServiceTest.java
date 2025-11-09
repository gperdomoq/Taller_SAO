package co.edu.uniandes.dse.ORManager_Back.services;

import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.InventarioRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;
import jakarta.transaction.Transactional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Date;

import org.junit.jupiter.api.BeforeEach;


@DataJpaTest
@Transactional
@Import(SolicitudInsumoInventarioService.class)
class SolicitudInsumoInventarioServiceTest {

    @Autowired
    private SolicitudInsumoInventarioService solicitudInsumoInventarioService;

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;

    @Autowired
    private InventarioRepository inventarioRepository;

    private SolicitudInsumoEntity solicitud;
    private InventarioEntity inventario;


    // Configuración inicial para las pruebas
    @BeforeEach
    void setUp() {
        inventario = new InventarioEntity();
        inventario.setCantidadDisponible(100);
        inventario.setPuntoReposicion(20);
        inventario = inventarioRepository.save(inventario);
        solicitud = new SolicitudInsumoEntity();
        solicitud.setCantidad(10);
        solicitud.setTipoInsumo("Guantes");
        solicitud.setEstado(SolicitudInsumoEntity.ESTADOSOLICITUD.PENDIENTE);
        solicitud.setFecha(new Date(0)); 
        solicitud = solicitudInsumoRepository.save(solicitud);
    }   



    // Prueba de asociación de inventario
    @Test
    void testAddInventario() throws Exception {
        InventarioEntity asociado = solicitudInsumoInventarioService.addInventario(solicitud.getId(), inventario.getId());

        assertNotNull(asociado);
        assertEquals(inventario.getId(), asociado.getId());

        SolicitudInsumoEntity solicitudActualizada = solicitudInsumoRepository.findById(solicitud.getId()).get();
        assertEquals(inventario.getId(), solicitudActualizada.getInventario().getId());
    }

    // Prueba de obtención de inventario
    @Test
    void testGetInventario() throws Exception {
        solicitud.setInventario(inventario);
        solicitud = solicitudInsumoRepository.save(solicitud);

        InventarioEntity inventarioObtenido = solicitudInsumoInventarioService.getInventario(solicitud.getId());

        assertNotNull(inventarioObtenido);
        assertEquals(inventario.getId(), inventarioObtenido.getId());
    }

    // Prueba de eliminación de inventario
    @Test
    void testRemoveInventario() throws Exception {
        solicitud.setInventario(inventario);
        solicitud = solicitudInsumoRepository.save(solicitud);

        solicitudInsumoInventarioService.removeInventario(solicitud.getId());

        SolicitudInsumoEntity solicitudActualizada = solicitudInsumoRepository.findById(solicitud.getId()).get();
        assertNull(solicitudActualizada.getInventario());
    }
}
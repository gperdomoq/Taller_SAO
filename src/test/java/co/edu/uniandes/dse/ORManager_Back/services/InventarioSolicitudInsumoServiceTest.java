package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity.ESTADOSOLICITUD;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.InventarioRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;


@DataJpaTest
@Transactional
@Import(InventarioSolicitudInsumoService.class)
class InventarioSolicitudInsumoServiceTest {

    @Autowired
    private InventarioSolicitudInsumoService inventarioSolicitudInsumoService;

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;

    private InventarioEntity inventario;
    private SolicitudInsumoEntity solicitud;


    // Configuración inicial para las pruebas
    @BeforeEach
    void setUp() {
        inventario = new InventarioEntity();
        inventario.setCantidadDisponible(300);
        inventario.setPuntoReposicion(80);
        inventario = inventarioRepository.save(inventario);
        solicitud = new SolicitudInsumoEntity();
        solicitud.setCantidad(20);
        solicitud.setTipoInsumo("Guantes");
        solicitud.setEstado(ESTADOSOLICITUD.PENDIENTE);
        solicitud.setFecha(new Date());
        solicitud = solicitudInsumoRepository.save(solicitud);
    }

    // Prueba de adición de solicitud
    @Test
    void testAddSolicitud() throws EntityNotFoundException {
        SolicitudInsumoEntity result = inventarioSolicitudInsumoService.addSolicitud(inventario.getId(), solicitud.getId());
        assertNotNull(result);
        assertEquals(inventario.getId(), result.getInventario().getId());
    }

    // Prueba de obtención de solicitudes
    @Test
    void testGetSolicitudes() throws EntityNotFoundException {
        solicitud.setInventario(inventario);
        inventario.getSolicitudesInsumo().add(solicitud);
        inventarioRepository.save(inventario);
        List<SolicitudInsumoEntity> solicitudes = inventarioSolicitudInsumoService.getSolicitudes(inventario.getId());
        assertNotNull(solicitudes);
        assertEquals(1, solicitudes.size());
        assertEquals(solicitud.getId(), solicitudes.get(0).getId());
    }

    // Prueba de reemplazo de solicitudes
    @Test
    void testReplaceSolicitudes() throws EntityNotFoundException {
        SolicitudInsumoEntity otraSolicitud = new SolicitudInsumoEntity();
        otraSolicitud.setCantidad(10);
        otraSolicitud.setTipoInsumo("Gasas");
        otraSolicitud.setEstado(ESTADOSOLICITUD.APROBADA);
        otraSolicitud.setFecha(new Date());
        otraSolicitud = solicitudInsumoRepository.save(otraSolicitud);
        List<SolicitudInsumoEntity> nuevasSolicitudes = new ArrayList<>();
        nuevasSolicitudes.add(otraSolicitud);
        List<SolicitudInsumoEntity> result = inventarioSolicitudInsumoService.replaceSolicitudes(inventario.getId(), nuevasSolicitudes);
        assertEquals(1, result.size());
        assertEquals(otraSolicitud.getId(), result.get(0).getId());
    }

    // Prueba de eliminación de solicitudes
    @Test
    void testRemoveSolicitud() throws EntityNotFoundException {
        solicitud.setInventario(inventario);
        inventario.getSolicitudesInsumo().add(solicitud);
        inventarioRepository.save(inventario);
        inventarioSolicitudInsumoService.removeSolicitud(inventario.getId(), solicitud.getId());
        assertFalse(inventario.getSolicitudesInsumo().contains(solicitud));
        assertNull(solicitud.getInventario());
    }
}
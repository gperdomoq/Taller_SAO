package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;


@DataJpaTest
@Transactional
@Import(SolicitudInsumoService.class)
class SolicitudInsumoServiceTest {

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;

    @Autowired
    private SolicitudInsumoService solicitudInsumoService;

    private SolicitudInsumoEntity solicitud;

    @BeforeEach
    void setUp() {
        solicitudInsumoRepository.deleteAll();

        solicitud = new SolicitudInsumoEntity();
        solicitud.setCantidad(10);
        solicitud.setEstado(SolicitudInsumoEntity.ESTADOSOLICITUD.PENDIENTE);
        solicitud.setFecha(new Date());
        solicitud.setTipoInsumo("Guantes");

        solicitud = solicitudInsumoService.createSolicitudInsumo(solicitud);
    }

    // Test para crear una nueva solicitud de insumo
    @Test
    void testCrearSolicitud() {
        assertNotNull(solicitud.getId());
        assertEquals("Guantes", solicitud.getTipoInsumo());
    }

    // Test para listar todas las solicitudes de insumo
    @Test
    void testListarSolicitudes() {
        List<SolicitudInsumoEntity> solicitudes = solicitudInsumoService.getSolicitudesInsumo();
        assertFalse(solicitudes.isEmpty());
        assertEquals(1, solicitudes.size());
    }

    // Test para obtener una solicitud de insumo por ID
    @Test
    void testObtenerPorId() {
        Optional<SolicitudInsumoEntity> encontrada = solicitudInsumoService.getSolicitudInsumo(solicitud.getId());
        assertTrue(encontrada.isPresent());
        assertEquals(solicitud.getId(), encontrada.get().getId());
    }

    // Test para buscar solicitudes por tipo de insumo
    @Test
    void testBuscarPorTipoInsumo() {
        List<SolicitudInsumoEntity> resultados = solicitudInsumoService.buscarPorTipoInsumo("Guantes");
        assertEquals(1, resultados.size());
        assertEquals("Guantes", resultados.get(0).getTipoInsumo());
    }

    // Test para buscar solicitudes por cantidad mayor a
    @Test
    void testBuscarPorCantidadMayorA() {
        List<SolicitudInsumoEntity> resultados = solicitudInsumoService.buscarPorCantidadMayorA(5);
        assertEquals(1, resultados.size());
    }

    // Test para buscar solicitudes por estado
    @Test
    void testBuscarPorEstado() {
        List<SolicitudInsumoEntity> resultados = solicitudInsumoService.buscarPorEstado("PENDIENTE");
        assertEquals(1, resultados.size());
        assertEquals(SolicitudInsumoEntity.ESTADOSOLICITUD.PENDIENTE, resultados.get(0).getEstado());
    }

    // Test para actualizar una solicitud existente
    @Test
    void testActualizarSolicitud() {
        solicitud.setEstado(SolicitudInsumoEntity.ESTADOSOLICITUD.APROBADA);
        SolicitudInsumoEntity actualizada = solicitudInsumoService.updateSolicitudInsumo(solicitud.getId(), solicitud);
        assertNotNull(actualizada);
        assertEquals(SolicitudInsumoEntity.ESTADOSOLICITUD.APROBADA, actualizada.getEstado());
    }

    // Test para eliminar una solicitud
    @Test
    void testEliminarSolicitud() {
        solicitudInsumoService.eliminarSolicitud(solicitud.getId());
        Optional<SolicitudInsumoEntity> eliminada = solicitudInsumoService.getSolicitudInsumo(solicitud.getId());
        assertTrue(eliminada.isEmpty());
    }
}
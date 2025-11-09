package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;
import jakarta.transaction.Transactional;

@DataJpaTest
@Transactional
@Import(CirugiaSolicitudInsumoService.class)
class CirugiaSolicitudInsumoServiceTest {

    @Autowired
    private CirugiaSolicitudInsumoService cirugiaSolicitudInsumoService;

    @Autowired
    private CirugiaRepository cirugiaRepository;

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;

    private CirugiaEntity cirugia;
    private SolicitudInsumoEntity solicitud;


    @BeforeEach
    void setUp() {
        cirugiaRepository.deleteAll();
        solicitudInsumoRepository.deleteAll();

        cirugia = new CirugiaEntity();
        cirugia.setProcedimiento("Cirugía prueba");
        cirugia.setSolicitudesinsumos(new ArrayList<>());
        cirugia = cirugiaRepository.save(cirugia);

        solicitud = new SolicitudInsumoEntity();
        solicitud.setCantidad(5);
        solicitud.setTipoInsumo("Prótesis");
        solicitud = solicitudInsumoRepository.save(solicitud);
    }


    // Prueba si se agrega una solicitud a una cirugía
    @Test
    void testAddSolicitudInsumo() throws EntityNotFoundException, IllegalOperationException {
        SolicitudInsumoEntity result =
                cirugiaSolicitudInsumoService.addSolicitudInsumo(cirugia.getId(), solicitud.getId());

        assertNotNull(result);
        assertEquals(solicitud.getId(), result.getId());

        CirugiaEntity refreshed = cirugiaRepository.findById(cirugia.getId()).orElseThrow();
        assertTrue(refreshed.getSolicitudesinsumos().contains(solicitud));
    }

    // Prueba si se obtienen las solicitudes de una cirugía
    @Test
    void testGetSolicitudes() throws EntityNotFoundException, IllegalOperationException {
        cirugiaSolicitudInsumoService.addSolicitudInsumo(cirugia.getId(), solicitud.getId());

        List<SolicitudInsumoEntity> solicitudes =
                cirugiaSolicitudInsumoService.getSolicitudes(cirugia.getId());

        assertEquals(1, solicitudes.size());
        assertEquals(solicitud.getId(), solicitudes.get(0).getId());
    }

    // Prueba si se obtiene una solicitud específica de una cirugía
    @Test
    void testGetSolicitud() throws EntityNotFoundException, IllegalOperationException {
        cirugiaSolicitudInsumoService.addSolicitudInsumo(cirugia.getId(), solicitud.getId());

        SolicitudInsumoEntity result =
                cirugiaSolicitudInsumoService.getSolicitud(cirugia.getId(), solicitud.getId());

        assertNotNull(result);
        assertEquals(solicitud.getId(), result.getId());
    }

    // Prueba si se reemplazan las solicitudes de una cirugía
    @Test
    void testReplaceSolicitudes() throws EntityNotFoundException {
        SolicitudInsumoEntity nueva = new SolicitudInsumoEntity();
        nueva.setCantidad(10);
        nueva.setTipoInsumo("Instrumento");
        nueva = solicitudInsumoRepository.save(nueva);

        List<SolicitudInsumoEntity> nuevas = new ArrayList<>();
        nuevas.add(nueva);

        List<SolicitudInsumoEntity> result =
                cirugiaSolicitudInsumoService.replaceSolicitudes(cirugia.getId(), nuevas);
        assertEquals(1, result.size());
        assertEquals(nueva.getId(), result.get(0).getId());
    }

    // Prueba si se elimina una solicitud de una cirugía
    @Test
    void testRemoveSolicitud() throws EntityNotFoundException, IllegalOperationException {
        cirugiaSolicitudInsumoService.addSolicitudInsumo(cirugia.getId(), solicitud.getId());

        cirugiaSolicitudInsumoService.removeSolicitud(cirugia.getId(), solicitud.getId());

        CirugiaEntity refreshed = cirugiaRepository.findById(cirugia.getId()).orElseThrow();
        assertFalse(refreshed.getSolicitudesinsumos().contains(solicitud));
    }

    // Prueba si se lanza excepción cuando la cirugía no existe al agregar solicitud
    @Test
    void testAddSolicitudInsumo_CirugiaNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.addSolicitudInsumo(999L, solicitud.getId()));
    }

    // Prueba si se lanza excepción cuando la solicitud no existe al agregar a cirugía
    @Test
    void testAddSolicitudInsumo_SolicitudNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.addSolicitudInsumo(cirugia.getId(), 999L));
    }

    // Prueba si se lanza excepción al agregar una solicitud ya asociada a la cirugía
    @Test
    void testAddSolicitudInsumo_AlreadyAssociated() throws Exception {
        cirugiaSolicitudInsumoService.addSolicitudInsumo(cirugia.getId(), solicitud.getId());
        assertThrows(IllegalOperationException.class,
                () -> cirugiaSolicitudInsumoService.addSolicitudInsumo(cirugia.getId(), solicitud.getId()));
    }

    // Prueba si se lanza excepción cuando la cirugía no existe al obtener solicitudes
    @Test
    void testGetSolicitudes_CirugiaNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.getSolicitudes(999L));
    }

    // Prueba si se lanza excepción cuando la cirugía no existe al obtener una solicitud
    @Test
    void testGetSolicitud_CirugiaNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.getSolicitud(999L, solicitud.getId()));
    }

    // Prueba si se lanza excepción cuando la solicitud no existe al obtenerla de una cirugía
    @Test
    void testGetSolicitud_SolicitudNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.getSolicitud(cirugia.getId(), 999L));
    }

    // Prueba si se lanza excepción cuando la solicitud no está asociada a la cirugía
    @Test
    void testGetSolicitud_NotAssociated() {
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.getSolicitud(cirugia.getId(), solicitud.getId()));
    }

    // Prueba si se lanza excepción cuando la cirugía no existe al reemplazar solicitudes
    @Test
    void testReplaceSolicitudes_CirugiaNotFound() {
        List<SolicitudInsumoEntity> vacia = new ArrayList<>();
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.replaceSolicitudes(999L, vacia));
    }

    // Prueba si se reemplazan las solicitudes con una lista vacía (debería limpiar)
    @Test
    void testReplaceSolicitudes_ListaVacia_Limpia() throws Exception {
        cirugiaSolicitudInsumoService.addSolicitudInsumo(cirugia.getId(), solicitud.getId());
        List<SolicitudInsumoEntity> out =
                cirugiaSolicitudInsumoService.replaceSolicitudes(cirugia.getId(), new ArrayList<>());
        assertTrue(out.isEmpty());
        CirugiaEntity refreshed = cirugiaRepository.findById(cirugia.getId()).orElseThrow();
        assertTrue(refreshed.getSolicitudesinsumos().isEmpty());
        SolicitudInsumoEntity refreshedSolicitud =
                solicitudInsumoRepository.findById(solicitud.getId()).orElseThrow();
        assertNull(refreshedSolicitud.getCirugia());
    }

    // Prueba si se lanza excepción cuando la cirugía no existe al eliminar una solicitud
    @Test
    void testReplaceSolicitudes_SetBackRef() throws Exception {
        SolicitudInsumoEntity s1 = new SolicitudInsumoEntity();
        s1.setCantidad(3);
        s1.setTipoInsumo("Insumo A");
        s1 = solicitudInsumoRepository.save(s1);
        SolicitudInsumoEntity s2 = new SolicitudInsumoEntity();
        s2.setCantidad(7);
        s2.setTipoInsumo("Insumo B");
        s2 = solicitudInsumoRepository.save(s2);
        List<SolicitudInsumoEntity> nuevas = new ArrayList<>();
        nuevas.add(s1);
        nuevas.add(s2);
        List<SolicitudInsumoEntity> result =
            cirugiaSolicitudInsumoService.replaceSolicitudes(cirugia.getId(), nuevas);
        assertEquals(2, result.size());
        SolicitudInsumoEntity rs1 = solicitudInsumoRepository.findById(s1.getId()).orElseThrow();
        SolicitudInsumoEntity rs2 = solicitudInsumoRepository.findById(s2.getId()).orElseThrow();
        assertEquals(cirugia.getId(), rs1.getCirugia().getId());
        assertEquals(cirugia.getId(), rs2.getCirugia().getId());
    }

    // Prueba si se lanza excepción cuando la cirugía no existe al eliminar una solicitud
    @Test
    void testRemoveSolicitud_CirugiaNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.removeSolicitud(999L, solicitud.getId()));
    }

    // Prueba si se lanza excepción cuando la solicitud no existe al eliminar de una cirugía
    @Test
    void testRemoveSolicitud_SolicitudNotFound() {
        assertThrows(EntityNotFoundException.class,
                () -> cirugiaSolicitudInsumoService.removeSolicitud(cirugia.getId(), 999L));
    }
}
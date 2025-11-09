package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;
import jakarta.transaction.Transactional;


@DataJpaTest
@Transactional
@Import(SolicitudInsumoCirugiaService.class)
class SolicitudInsumoCirugiaServiceTest {

    @Autowired
    private SolicitudInsumoCirugiaService service;

    @Autowired
    private SolicitudInsumoRepository solicitudRepository;

    @Autowired
    private CirugiaRepository cirugiaRepository;

    private SolicitudInsumoEntity solicitud;
    private CirugiaEntity cirugia;


    // Método de configuración para los tests
    @BeforeEach
    void setUp() {
        solicitudRepository.deleteAll();
        cirugiaRepository.deleteAll();
        cirugia = new CirugiaEntity();
        cirugia.setProcedimiento("Cirugía inicial");
        cirugiaRepository.save(cirugia);
        solicitud = new SolicitudInsumoEntity();
        solicitud.setTipoInsumo("Insumo inicial");
        solicitudRepository.save(solicitud);
    }


    // Test para agregar una cirugía a una solicitud
    @Test
    void testAddCirugia() throws EntityNotFoundException {
        CirugiaEntity result = service.addCirugia(solicitud.getId(), cirugia.getId());

        assertNotNull(result);
        assertEquals(cirugia.getId(), result.getId());
        assertEquals(cirugia, solicitud.getCirugia());
        assertTrue(cirugia.getSolicitudesinsumos().contains(solicitud));
    }

    // Test para obtener una cirugía de una solicitud
    @Test
    void testGetCirugia() throws EntityNotFoundException {
        service.addCirugia(solicitud.getId(), cirugia.getId());
        CirugiaEntity result = service.getCirugia(solicitud.getId());

        assertNotNull(result);
        assertEquals(cirugia.getId(), result.getId());
    }

    // Test para eliminar una cirugía de una solicitud
    @Test
    void testRemoveCirugia() throws EntityNotFoundException {
        service.addCirugia(solicitud.getId(), cirugia.getId());
        service.removeCirugia(solicitud.getId());

        assertNull(solicitud.getCirugia());
        assertFalse(cirugia.getSolicitudesinsumos().contains(solicitud));
    }
}
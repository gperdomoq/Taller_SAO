package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.DocumentoMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;

import java.util.Arrays;

@DataJpaTest
@Transactional
@Import(CirugiaDocumentoMedicoService.class)
class CirugiaDocumentoMedicoServiceTest {

    @Autowired private CirugiaDocumentoMedicoService service;
    @Autowired private TestEntityManager em;

    private CirugiaEntity cirugia;
    private PacienteEntity paciente;
    private DocumentoMedicoEntity doc1, doc2;

    @BeforeEach
    void setUp() {
        cirugia = new CirugiaEntity();
        cirugia.setProcedimiento("Herniorrafia");
        cirugia.setFecha(LocalDate.now());
        em.persist(cirugia);

        paciente = new PacienteEntity();
        paciente.setNombre("Paciente Uno");
        paciente.setContacto("3000000000");
        paciente.setNoHistoria("HC-001");
        em.persist(paciente);

        doc1 = new DocumentoMedicoEntity();
        doc1.setPaciente(paciente);
        doc1.setUriArchivo("s3://doc1");
        doc1.setFecha(LocalDateTime.now().minusDays(2));
        doc1.setDescripcion("RX Preoperatoria");
        em.persist(doc1);

        doc2 = new DocumentoMedicoEntity();
        doc2.setPaciente(paciente);
        doc2.setUriArchivo("s3://doc2");
        doc2.setFecha(LocalDateTime.now().minusDays(1));
        doc2.setDescripcion("Laboratorio");
        em.persist(doc2);

        em.flush();
        em.clear();
    }

    @Test
    void testAdd_get_ok() throws Exception {
        service.addDocumentoToCirugia(cirugia.getId(), doc1.getId());
        List<DocumentoMedicoEntity> list = service.getDocumentosByCirugia(cirugia.getId());
        assertEquals(1, list.size());
        assertEquals(doc1.getId(), list.get(0).getId());
    }

    @Test
    void testReplace_ok() throws Exception {
        // primero asocia doc1
        service.addDocumentoToCirugia(cirugia.getId(), doc1.getId());
        // reemplaza por doc2
        service.replaceDocumentos(cirugia.getId(), Arrays.asList(doc2.getId()));
        List<DocumentoMedicoEntity> list = service.getDocumentosByCirugia(cirugia.getId());
        assertEquals(1, list.size());
        assertEquals(doc2.getId(), list.get(0).getId());
        // doc1 debe quedar sin cirugía
        DocumentoMedicoEntity d1 = em.find(DocumentoMedicoEntity.class, doc1.getId());
        assertNull(d1.getCirugia());
    }

    @Test
    void testRemove_ok() throws Exception {
        service.addDocumentoToCirugia(cirugia.getId(), doc2.getId());
        service.removeDocumentoFromCirugia(cirugia.getId(), doc2.getId());
        List<DocumentoMedicoEntity> list = service.getDocumentosByCirugia(cirugia.getId());
        assertTrue(list.isEmpty());
        assertNull(em.find(DocumentoMedicoEntity.class, doc2.getId()).getCirugia());
    }

    @Test
    void testInvalidIds() {
        assertThrows(EntityNotFoundException.class, () -> service.addDocumentoToCirugia(0L, doc1.getId()));
        assertThrows(EntityNotFoundException.class, () -> service.addDocumentoToCirugia(cirugia.getId(), 0L));
        assertThrows(EntityNotFoundException.class, () -> service.getDocumentosByCirugia(0L));
    }
}


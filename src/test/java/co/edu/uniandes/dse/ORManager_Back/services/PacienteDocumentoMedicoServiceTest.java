package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.DocumentoMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;

@DataJpaTest
@Transactional
@Import(PacienteDocumentoMedicoService.class)
class PacienteDocumentoMedicoServiceTest {

    @Autowired private PacienteDocumentoMedicoService service;
    @Autowired private TestEntityManager em;

    private PacienteEntity pA, pB;
    private DocumentoMedicoEntity d1, d2, d3;

    @BeforeEach
    void setUp() {
        pA = new PacienteEntity();
        pA.setNombre("Paciente A");
        pA.setContacto("3110000000");
        pA.setNoHistoria("A-001");
        em.persist(pA);

        pB = new PacienteEntity();
        pB.setNombre("Paciente B");
        pB.setContacto("3220000000");
        pB.setNoHistoria("B-001");
        em.persist(pB);

        d1 = new DocumentoMedicoEntity();
        d1.setPaciente(pA);
        d1.setUriArchivo("s3://d1");
        d1.setFecha(LocalDateTime.now().minusDays(3));
        d1.setDescripcion("Doc A1");
        em.persist(d1);

        d2 = new DocumentoMedicoEntity();
        d2.setPaciente(pA);
        d2.setUriArchivo("s3://d2");
        d2.setFecha(LocalDateTime.now().minusDays(2));
        d2.setDescripcion("Doc A2");
        em.persist(d2);

        d3 = new DocumentoMedicoEntity();
        d3.setPaciente(pB);
        d3.setUriArchivo("s3://d3");
        d3.setFecha(LocalDateTime.now().minusDays(1));
        d3.setDescripcion("Doc B1");
        em.persist(d3);

        em.flush();
        em.clear();
    }

    @Test
    void testAddDocumento_reasignacion_ok() throws Exception {
        // d3 pertenece a pB; se reasigna a pA
        DocumentoMedicoEntity r = service.addDocumentoToPaciente(pA.getId(), d3.getId());
        assertEquals(pA.getId(), r.getPaciente().getId());

        List<DocumentoMedicoEntity> docsA = service.getDocumentosByPaciente(pA.getId());
        assertEquals(3, docsA.size());
        assertTrue(docsA.stream().anyMatch(x -> x.getId().equals(d3.getId())));
    }

    @Test
    void testGetDocumentos_ok() throws Exception {
        List<DocumentoMedicoEntity> docs = service.getDocumentosByPaciente(pA.getId());
        assertEquals(2, docs.size());
    }

    @Test
    void testReplaceDocumentos_sinRemover_ok() throws Exception {
        // No removemos para no violar FK NOT NULL: pasamos mismos IDs + (opcional) alguno que ya reasignamos
        List<DocumentoMedicoEntity> before = service.getDocumentosByPaciente(pA.getId());
        List<DocumentoMedicoEntity> after = service.replaceDocumentos(pA.getId(),
                Arrays.asList(before.get(0).getId(), before.get(1).getId()));
        assertEquals(before.size(), after.size());
    }

    @Test
    void testInvalidIds() {
        assertThrows(EntityNotFoundException.class, () -> service.addDocumentoToPaciente(0L, d1.getId()));
        assertThrows(EntityNotFoundException.class, () -> service.addDocumentoToPaciente(pA.getId(), 0L));
        assertThrows(EntityNotFoundException.class, () -> service.getDocumentosByPaciente(0L));
    }
}

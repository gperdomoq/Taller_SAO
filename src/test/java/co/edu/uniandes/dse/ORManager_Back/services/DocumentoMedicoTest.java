package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
import co.edu.uniandes.dse.ORManager_Back.entities.TipoDocumentoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(DocumentoMedicoService.class)
class DocumentoMedicoServiceTest {

    @Autowired
    private DocumentoMedicoService documentoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<DocumentoMedicoEntity> docList = new ArrayList<>();
    private PacienteEntity paciente;

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from DocumentoMedicoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from PacienteEntity").executeUpdate();
    }

    private void insertData() {
        paciente = factory.manufacturePojo(PacienteEntity.class);
        paciente.setNombre("Paciente X");
        paciente.setContacto("px@mail.com");
        entityManager.persist(paciente);

        for (int i = 0; i < 3; i++) {
            DocumentoMedicoEntity doc = factory.manufacturePojo(DocumentoMedicoEntity.class);
            doc.setTipo(TipoDocumentoEntity.LABORATORIO);
            doc.setUriArchivo("s3://bucket/doc_" + i + ".pdf");
            doc.setFecha(LocalDateTime.now().minusDays(i));
            doc.setPaciente(paciente); // si tu entidad lo exige
            entityManager.persist(doc);
            docList.add(doc);
        }
    }

    @Test
    void testCreateDocumento() throws IllegalOperationException {
        DocumentoMedicoEntity newDoc = factory.manufacturePojo(DocumentoMedicoEntity.class);
        newDoc.setTipo(TipoDocumentoEntity.RADIOGRAFIA);
        newDoc.setUriArchivo("s3://bucket/new.pdf");
        newDoc.setFecha(LocalDateTime.now());
        newDoc.setPaciente(paciente);

        DocumentoMedicoEntity result = documentoService.createDocumento(newDoc);

        assertNotNull(result);
        DocumentoMedicoEntity stored = entityManager.find(DocumentoMedicoEntity.class, result.getId());
        assertEquals(newDoc.getTipo(), stored.getTipo());
        assertEquals(newDoc.getUriArchivo(), stored.getUriArchivo());
        assertEquals(newDoc.getFecha(), stored.getFecha());
    }

    @Test
    void testCreateDocumentoInvalidTipo() {
        assertThrows(IllegalOperationException.class, () -> {
            DocumentoMedicoEntity newDoc = new DocumentoMedicoEntity();
            newDoc.setUriArchivo("s3://bucket/new.pdf");
            newDoc.setFecha(LocalDateTime.now());
            newDoc.setPaciente(paciente);
            documentoService.createDocumento(newDoc);
        });
    }

    @Test
    void testGetDocumentos() {
        List<DocumentoMedicoEntity> list = documentoService.getDocumentos();
        assertEquals(docList.size(), list.size());
    }

    @Test
    void testGetDocumento() throws EntityNotFoundException {
        DocumentoMedicoEntity entity = docList.get(0);
        DocumentoMedicoEntity result = documentoService.getDocumento(entity.getId());
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
        assertEquals(entity.getUriArchivo(), result.getUriArchivo());
    }

    @Test
    void testGetDocumentoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> documentoService.getDocumento(0L));
    }

    @Test
    void testUpdateDocumento() throws EntityNotFoundException, IllegalOperationException {
        DocumentoMedicoEntity base = docList.get(0);
        DocumentoMedicoEntity pojo = factory.manufacturePojo(DocumentoMedicoEntity.class);
        pojo.setTipo(TipoDocumentoEntity.ECOGRAFIA);
        pojo.setUriArchivo("s3://bucket/updated.pdf");
        pojo.setFecha(LocalDateTime.now());

        DocumentoMedicoEntity updated = documentoService.updateDocumento(base.getId(), pojo);

        DocumentoMedicoEntity stored = entityManager.find(DocumentoMedicoEntity.class, base.getId());
        assertEquals(updated.getId(), stored.getId());
        assertEquals(TipoDocumentoEntity.ECOGRAFIA, stored.getTipo());
        assertEquals("s3://bucket/updated.pdf", stored.getUriArchivo());
    }

    @Test
    void testUpdateDocumentoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            DocumentoMedicoEntity pojo = new DocumentoMedicoEntity();
            pojo.setTipo(TipoDocumentoEntity.OTRO);
            pojo.setUriArchivo("uri");
            pojo.setFecha(LocalDateTime.now());
            documentoService.updateDocumento(0L, pojo);
        });
    }

    @Test
    void testDeleteDocumento() throws EntityNotFoundException {
        DocumentoMedicoEntity entity = docList.get(0);
        documentoService.deleteDocumento(entity.getId());
        DocumentoMedicoEntity deleted = entityManager.find(DocumentoMedicoEntity.class, entity.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteDocumentoInexistente() {
        assertThrows(EntityNotFoundException.class, () -> documentoService.deleteDocumento(0L));
    }
}
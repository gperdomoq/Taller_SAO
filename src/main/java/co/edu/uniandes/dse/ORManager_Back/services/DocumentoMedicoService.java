package co.edu.uniandes.dse.ORManager_Back.services;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.DocumentoMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.DocumentoMedicoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DocumentoMedicoService {

    @Autowired
    private DocumentoMedicoRepository documentoRepository;

    /**
     * Crear un nuevo Documento Médico
     */
    @Transactional
    public DocumentoMedicoEntity createDocumento(DocumentoMedicoEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de un documento médico");

        if (entity.getTipo() == null)
            throw new IllegalOperationException("El tipo de documento es obligatorio");
        if (entity.getUriArchivo() == null || entity.getUriArchivo().isEmpty())
            throw new IllegalOperationException("La URI del archivo no puede estar vacía");
        if (entity.getFecha() == null)
            throw new IllegalOperationException("La fecha del documento es obligatoria");

        log.info("Termina proceso de creación de un documento médico");
        return documentoRepository.save(entity);
    }

    /**
     * Obtener todos los documentos médicos
     */
    @Transactional
    public List<DocumentoMedicoEntity> getDocumentos() {
        log.info("Inicia proceso de consultar todos los documentos médicos");
        return documentoRepository.findAll();
    }

    /**
     * Buscar un documento médico por ID
     */
    @Transactional
    public DocumentoMedicoEntity getDocumento(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el documento médico con id = {0}", id);
        Optional<DocumentoMedicoEntity> doc = documentoRepository.findById(id);
        if (doc.isEmpty())
            throw new EntityNotFoundException("Documento médico no encontrado");
        return doc.get();
    }

    /**
     * Actualizar un documento médico
     */
    @Transactional
    public DocumentoMedicoEntity updateDocumento(Long id, DocumentoMedicoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el documento médico con id = {0}", id);
        Optional<DocumentoMedicoEntity> current = documentoRepository.findById(id);
        if (current.isEmpty())
            throw new EntityNotFoundException("Documento médico no encontrado");

        if (entity.getTipo() == null)
            throw new IllegalOperationException("El tipo de documento es obligatorio");
        if (entity.getUriArchivo() == null || entity.getUriArchivo().isEmpty())
            throw new IllegalOperationException("La URI del archivo no puede estar vacía");
        if (entity.getFecha() == null)
            throw new IllegalOperationException("La fecha del documento es obligatoria");

        entity.setId(id);
        log.info("Termina proceso de actualizar el documento médico con id = {0}", id);
        return documentoRepository.save(entity);
    }

    /**
     * Eliminar un documento médico
     */
    @Transactional
    public void deleteDocumento(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar el documento médico con id = {0}", id);
        Optional<DocumentoMedicoEntity> doc = documentoRepository.findById(id);
        if (doc.isEmpty())
            throw new EntityNotFoundException("Documento médico no encontrado");

        documentoRepository.deleteById(id);
        log.info("Termina proceso de borrar el documento médico con id = {0}", id);
    }
}
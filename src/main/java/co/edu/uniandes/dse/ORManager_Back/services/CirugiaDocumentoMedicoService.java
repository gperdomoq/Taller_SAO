package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.DocumentoMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.DocumentoMedicoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CirugiaDocumentoMedicoService {

    @Autowired private CirugiaRepository cirugiaRepository;
    @Autowired private DocumentoMedicoRepository documentoRepository;

    /** 1) Asociar un documento existente a una cirugía (1:N) */
    @Transactional
    public DocumentoMedicoEntity addDocumentoToCirugia(Long cirugiaId, Long documentoId)
            throws EntityNotFoundException {
        log.info("Asociando documento {} a cirugía {}", documentoId, cirugiaId);

        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        DocumentoMedicoEntity doc = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new EntityNotFoundException("Documento médico no encontrado"));

        if (!cirugia.getDocumentosmedicos().contains(doc)) {
            cirugia.getDocumentosmedicos().add(doc);
        }
        doc.setCirugia(cirugia);

        documentoRepository.save(doc); // dueña de la FK
        return doc;
    }

    /** 2) Obtener documentos de una cirugía */
    @Transactional
    public List<DocumentoMedicoEntity> getDocumentosByCirugia(Long cirugiaId) throws EntityNotFoundException {
        log.info("Consultando documentos de la cirugía {}", cirugiaId);

        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        // Opción A: por la colección
        return cirugia.getDocumentosmedicos();

        // Opción B: por repo (si agregaste el finder)
        // return documentoRepository.findByCirugia_Id(cirugiaId);
    }

    /** 3) Reemplazar todos los documentos asociados a una cirugía por una nueva lista */
    @Transactional
    public List<DocumentoMedicoEntity> replaceDocumentos(Long cirugiaId, List<Long> nuevosDocumentoIds)
            throws EntityNotFoundException {
        log.info("Reemplazando documentos de cirugía {} por {} items",
                 cirugiaId, (nuevosDocumentoIds == null ? 0 : nuevosDocumentoIds.size()));

        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        // Desasociar actuales
        for (DocumentoMedicoEntity d : new ArrayList<>(cirugia.getDocumentosmedicos())) {
            d.setCirugia(null);
            documentoRepository.save(d);
        }
        cirugia.getDocumentosmedicos().clear();

        // Asociar nuevos por ID (evitas estados detached)
        List<DocumentoMedicoEntity> nuevos = new ArrayList<>();
        if (nuevosDocumentoIds != null) {
            for (Long docId : nuevosDocumentoIds) {
                DocumentoMedicoEntity d = documentoRepository.findById(docId)
                        .orElseThrow(() -> new EntityNotFoundException("Documento médico no encontrado (id=" + docId + ")"));
                d.setCirugia(cirugia);
                documentoRepository.save(d);
                nuevos.add(d);
            }
        }

        cirugia.getDocumentosmedicos().addAll(nuevos);
        cirugiaRepository.save(cirugia);

        return cirugia.getDocumentosmedicos();
    }

    /** 4) Remover un documento de una cirugía */
    @Transactional
    public void removeDocumentoFromCirugia(Long cirugiaId, Long documentoId) throws EntityNotFoundException {
        log.info("Removiendo documento {} de cirugía {}", documentoId, cirugiaId);

        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        DocumentoMedicoEntity doc = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new EntityNotFoundException("Documento médico no encontrado"));

        if (!cirugia.getDocumentosmedicos().contains(doc)) {
            throw new EntityNotFoundException("El documento no está asociado a esta cirugía");
        }

        cirugia.getDocumentosmedicos().remove(doc);
        doc.setCirugia(null);

        documentoRepository.save(doc);
        cirugiaRepository.save(cirugia);
    }
}

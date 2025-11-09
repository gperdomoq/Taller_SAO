package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.DocumentoMedicoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.DocumentoMedicoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PacienteRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class PacienteDocumentoMedicoService {

    @Autowired private PacienteRepository pacienteRepository;
    @Autowired private DocumentoMedicoRepository documentoRepository;

    /** Asocia un documento existente a un paciente (FK en Documento). */
    @Transactional
    public DocumentoMedicoEntity addDocumentoToPaciente(Long pacienteId, Long documentoId)
            throws EntityNotFoundException {

        log.info("Asociando documento {} a paciente {}", documentoId, pacienteId);

        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado"));

        DocumentoMedicoEntity doc = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new EntityNotFoundException("Documento médico no encontrado"));

        // Si el documento ya pertenece a otro paciente, desvincularlo de allá
        if (doc.getPaciente() != null && doc.getPaciente().getId() != null
                && !doc.getPaciente().getId().equals(pacienteId)) {
            PacienteEntity anterior = doc.getPaciente();
            anterior.getDocumentos().remove(doc);
            // no guardamos 'anterior' explícitamente; JPA lo sincroniza al final si es gestionado
        }

        doc.setPaciente(paciente);
        if (!paciente.getDocumentos().contains(doc)) {
            paciente.getDocumentos().add(doc);
        }

        return documentoRepository.save(doc); // dueña de la FK
    }

    /** Obtiene los documentos de un paciente (vía colección mapeada). */
    @Transactional
    public List<DocumentoMedicoEntity> getDocumentosByPaciente(Long pacienteId) throws EntityNotFoundException {
        log.info("Consultando documentos del paciente {}", pacienteId);

        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado"));

        return paciente.getDocumentos();
    }

    /**
     * Reemplaza TODOS los documentos de un paciente por los indicados (IDs).
     * Ojo: con orphanRemoval=true en Paciente.documentos, los documentos que se
     * quiten de la lista y queden sin paciente serán ELIMINADOS.
     */
    @Transactional
    public List<DocumentoMedicoEntity> replaceDocumentos(Long pacienteId, List<Long> nuevosDocumentoIds)
            throws EntityNotFoundException {

        log.info("Reemplazando documentos del paciente {} por {}", pacienteId,
                 (nuevosDocumentoIds == null ? 0 : nuevosDocumentoIds.size()));

        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado"));

        List<DocumentoMedicoEntity> actuales = new ArrayList<>(paciente.getDocumentos());
        Set<Long> nuevosIdsSet = nuevosDocumentoIds == null ? new HashSet<>() : new HashSet<>(nuevosDocumentoIds);

        // 1) Remover los que ya no deben estar
        for (DocumentoMedicoEntity d : actuales) {
            if (!nuevosIdsSet.contains(d.getId())) {
                paciente.getDocumentos().remove(d); // con orphanRemoval=true esto elimina si queda sin dueño
                d.setPaciente(null);
                documentoRepository.save(d);
            }
        }

        // 2) Agregar/asegurar los nuevos
        if (nuevosDocumentoIds != null) {
            for (Long id : nuevosDocumentoIds) {
                DocumentoMedicoEntity d = documentoRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Documento médico no encontrado (id=" + id + ")"));

                // Si pertenecía a otro paciente, quitarlo de allá
                if (d.getPaciente() != null && d.getPaciente().getId() != null
                        && !d.getPaciente().getId().equals(pacienteId)) {
                    d.getPaciente().getDocumentos().remove(d);
                }

                d.setPaciente(paciente);
                if (!paciente.getDocumentos().contains(d)) {
                    paciente.getDocumentos().add(d);
                }
                documentoRepository.save(d);
            }
        }

        return paciente.getDocumentos();
    }

    /**
     * Desasocia un documento del paciente.
     * Con orphanRemoval=true en Paciente.documentos, esto provoca DELETE del documento si queda huérfano.
     */
    @Transactional
    public void removeDocumentoFromPaciente(Long pacienteId, Long documentoId) throws EntityNotFoundException {
        log.info("Removiendo documento {} del paciente {}", documentoId, pacienteId);

        PacienteEntity paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new EntityNotFoundException("Paciente no encontrado"));

        DocumentoMedicoEntity doc = documentoRepository.findById(documentoId)
                .orElseThrow(() -> new EntityNotFoundException("Documento médico no encontrado"));

        if (!paciente.getDocumentos().contains(doc)) {
            throw new EntityNotFoundException("El documento no está asociado a este paciente");
        }

        paciente.getDocumentos().remove(doc); // con orphanRemoval=true -> DELETE del doc si queda sin paciente
        doc.setPaciente(null);
        documentoRepository.save(doc);
    }
}

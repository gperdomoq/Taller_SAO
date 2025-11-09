package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.RegistroEstadoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CirugiaRegistroEstadoService {

    @Autowired private CirugiaRepository cirugiaRepository;
    @Autowired private RegistroEstadoRepository registroRepository;

    /**
     * Asocia un registro existente a una cirugía (setea la FK en el registro).
     */
    @Transactional
    public RegistroEstadoEntity addRegistroToCirugia(Long cirugiaId, Long registroId)
            throws EntityNotFoundException {

        log.info("Asociando registro {} a cirugía {}", registroId, cirugiaId);

        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        RegistroEstadoEntity registro = registroRepository.findById(registroId)
                .orElseThrow(() -> new EntityNotFoundException("Registro de estado no encontrado"));

        registro.setCirugia(cirugia);
        return registroRepository.save(registro);
    }

    /**
     * Devuelve el historial de una cirugía, ordenado por fecha ascendente.
     */
    @Transactional
    public List<RegistroEstadoEntity> getRegistrosByCirugia(Long cirugiaId) throws EntityNotFoundException {
        log.info("Consultando historial de la cirugía {}", cirugiaId);

        // Verificar existencia de la cirugía
        cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        return registroRepository.findByCirugia_IdOrderByFechaAsc(cirugiaId);
    }

    /**
     * Reemplaza el historial de una cirugía por una nueva lista de IDs de registros existentes.
     * (Desasocia todos y asocia solo los indicados)
     */
    @Transactional
    public List<RegistroEstadoEntity> replaceRegistros(Long cirugiaId, List<Long> nuevosRegistroIds)
            throws EntityNotFoundException {

        log.info("Reemplazando historial de la cirugía {} por {} registros",
                 cirugiaId, nuevosRegistroIds == null ? 0 : nuevosRegistroIds.size());

        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        // 1) Desasociar todos los actuales
        List<RegistroEstadoEntity> actuales = registroRepository.findByCirugia_IdOrderByFechaAsc(cirugiaId);
        for (RegistroEstadoEntity r : actuales) {
            r.setCirugia(null);
            registroRepository.save(r);
        }

        // 2) Asociar los nuevos (por ID)
        List<RegistroEstadoEntity> nuevosGestionados = new ArrayList<>();
        if (nuevosRegistroIds != null) {
            for (Long regId : nuevosRegistroIds) {
                RegistroEstadoEntity r = registroRepository.findById(regId)
                        .orElseThrow(() -> new EntityNotFoundException("Registro de estado no encontrado (id=" + regId + ")"));
                r.setCirugia(cirugia);
                nuevosGestionados.add(registroRepository.save(r));
            }
        }
        return nuevosGestionados;
    }

    /**
     * Elimina la relación entre un registro específico y una cirugía.
     */
    @Transactional
    public void removeRegistroFromCirugia(Long cirugiaId, Long registroId) throws EntityNotFoundException {
        log.info("Removiendo registro {} de la cirugía {}", registroId, cirugiaId);

        // Verificar existencia de la cirugía
        cirugiaRepository.findById(cirugiaId)
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));

        RegistroEstadoEntity reg = registroRepository.findById(registroId)
                .orElseThrow(() -> new EntityNotFoundException("Registro de estado no encontrado"));

        if (reg.getCirugia() == null || !reg.getCirugia().getId().equals(cirugiaId)) {
            throw new EntityNotFoundException("El registro no está asociado a esta cirugía");
        }

        reg.setCirugia(null);
        registroRepository.save(reg);
    }
}

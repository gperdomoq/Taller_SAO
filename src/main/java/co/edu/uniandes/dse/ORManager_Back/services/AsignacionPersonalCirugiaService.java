package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionPersonalEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AsignacionPersonalRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class AsignacionPersonalCirugiaService {

    @Autowired
    private CirugiaRepository cirugiaRepository;

    @Autowired
    private AsignacionPersonalRepository asignacionPersonalRepository;

    /** Asocia una cirugía a una asignación de personal. */
    public CirugiaEntity addCirugia(Long asignacionPersonalId, Long cirugiaId) throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionPersonalRepository.findById(asignacionPersonalId)
            .orElseThrow(() -> new EntityNotFoundException("AsignacionPersonal no encontrada"));
        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
            .orElseThrow(() -> new EntityNotFoundException("Cirugia no encontrada"));

        // Quitar vínculo anterior si existía (coherencia bidireccional)
        CirugiaEntity anterior = asignacion.getCirugia();
        if (anterior != null && anterior.getAsignacionespersonales() != null) {
            anterior.getAsignacionespersonales().remove(asignacion);
        }

        // Set owning side
        asignacion.setCirugia(cirugia);
        // Lado inverso (si está mapeado)
        if (cirugia.getAsignacionespersonales() != null && !cirugia.getAsignacionespersonales().contains(asignacion)) {
            cirugia.getAsignacionespersonales().add(asignacion);
        }

        log.info("Asociada cirugía id={} a asignación-personal id={}", cirugiaId, asignacionPersonalId);
        return cirugia;
    }

    /** Obtiene la cirugía asociada. Lanza si no hay. */
    @Transactional(readOnly = true)
    public CirugiaEntity getCirugia(Long asignacionPersonalId) throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionPersonalRepository.findById(asignacionPersonalId)
            .orElseThrow(() -> new EntityNotFoundException("AsignacionPersonal no encontrada"));

        CirugiaEntity cirugia = asignacion.getCirugia();
        if (cirugia == null) {
            throw new EntityNotFoundException("La AsignacionPersonal con id " + asignacionPersonalId + " no tiene cirugía asociada");
        }
        return cirugia;
    }

    /** Reemplaza la cirugía asociada. */
    public CirugiaEntity replaceCirugia(Long asignacionPersonalId, Long cirugiaId) throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionPersonalRepository.findById(asignacionPersonalId)
            .orElseThrow(() -> new EntityNotFoundException("AsignacionPersonal no encontrada"));
        CirugiaEntity nueva = cirugiaRepository.findById(cirugiaId)
            .orElseThrow(() -> new EntityNotFoundException("Cirugia no encontrada"));

        CirugiaEntity anterior = asignacion.getCirugia();
        if (anterior != null && anterior.getAsignacionespersonales() != null) {
            anterior.getAsignacionespersonales().remove(asignacion);
        }

        asignacion.setCirugia(nueva);
        if (nueva.getAsignacionespersonales() != null && !nueva.getAsignacionespersonales().contains(asignacion)) {
            nueva.getAsignacionespersonales().add(asignacion);
        }

        log.info("Reemplazada cirugía id={} en asignación-personal id={}", cirugiaId, asignacionPersonalId);
        return nueva;
    }

    /** Elimina la asociación de cirugía. Lanza si no hay. */
    public void removeCirugia(Long asignacionPersonalId) throws EntityNotFoundException {
        AsignacionPersonalEntity asignacion = asignacionPersonalRepository.findById(asignacionPersonalId)
            .orElseThrow(() -> new EntityNotFoundException("AsignacionPersonal no encontrada"));

        CirugiaEntity cirugia = asignacion.getCirugia();
        if (cirugia == null) {
            throw new EntityNotFoundException("La AsignacionPersonal con id " + asignacionPersonalId + " no tiene cirugía asociada");
        }

        asignacion.setCirugia(null);
        if (cirugia.getAsignacionespersonales() != null) {
            cirugia.getAsignacionespersonales().remove(asignacion);
        }

        log.info("Eliminada asociación de cirugía id={} con asignación-personal id={}", cirugia.getId(), asignacionPersonalId);
    }
}

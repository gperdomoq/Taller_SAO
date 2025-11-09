package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionEquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AsignacionEquipoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
public class AsignacionEquipoCirugiaService {

    @Autowired private CirugiaRepository cirugiaRepository;
    @Autowired private AsignacionEquipoRepository asignacionEquipoRepository;

    /** Asocia una cirugía a una asignación de equipo. */
    public CirugiaEntity addCirugia(Long asignacionEquipoId, Long cirugiaId) throws EntityNotFoundException {
        AsignacionEquipoEntity asign = asignacionEquipoRepository.findById(asignacionEquipoId)
            .orElseThrow(() -> new EntityNotFoundException("AsignacionEquipo no encontrada"));
        CirugiaEntity cirugia = cirugiaRepository.findById(cirugiaId)
            .orElseThrow(() -> new EntityNotFoundException("Cirugia no encontrada"));

        // Quitar vínculo previo (si existía) para mantener coherencia bidireccional
        CirugiaEntity anterior = asign.getCirugia();
        if (anterior != null && anterior.getAsignacionesequipos() != null) {
            anterior.getAsignacionesequipos().remove(asign);
        }

        // Lado dueño (many-to-one)
        asign.setCirugia(cirugia);
        // Lado inverso (one-to-many), si está mapeado
        if (cirugia.getAsignacionesequipos() != null && !cirugia.getAsignacionesequipos().contains(asign)) {
            cirugia.getAsignacionesequipos().add(asign);
        }

        log.info("Asociada cirugía id={} a asignación-equipo id={}", cirugiaId, asignacionEquipoId);
        return cirugia;
    }

    /** Obtiene la cirugía asociada. Lanza si no hay. */
    @Transactional(readOnly = true)
    public CirugiaEntity getCirugia(Long asignacionEquipoId) throws EntityNotFoundException {
        AsignacionEquipoEntity asign = asignacionEquipoRepository.findById(asignacionEquipoId)
            .orElseThrow(() -> new EntityNotFoundException("AsignacionEquipo no encontrada"));

        CirugiaEntity cirugia = asign.getCirugia();
        if (cirugia == null) {
            throw new EntityNotFoundException(
                "La AsignacionEquipo con id " + asignacionEquipoId + " no tiene cirugía asociada");
        }
        return cirugia;
    }

    @Transactional
	public CirugiaEntity replaceCirugia(Long asignacionEquipoId, Long cirugiaId) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar la cirugía de la asignación-equipo con id = {0}", asignacionEquipoId);
		Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
		if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");

		Optional<AsignacionEquipoEntity> asignacionEquipoEntity = asignacionEquipoRepository.findById(asignacionEquipoId);
		if (asignacionEquipoEntity.isEmpty())
            throw new EntityNotFoundException("AsignacionEquipo no encontrado");

		asignacionEquipoEntity.get().setCirugia(cirugiaEntity.get());
		log.info("Termina proceso de asociar la cirugía con id = {0} a la asignación-equipo con id = {1}", cirugiaId, asignacionEquipoId);
		return cirugiaEntity.get();
	}
    /** Elimina la asociación de cirugía. Lanza si no hay. */
    public void removeCirugia(Long asignacionEquipoId) throws EntityNotFoundException {
        AsignacionEquipoEntity asign = asignacionEquipoRepository.findById(asignacionEquipoId)
            .orElseThrow(() -> new EntityNotFoundException("AsignacionEquipo no encontrada"));

        CirugiaEntity cirugia = asign.getCirugia();
        if (cirugia == null) {
            throw new EntityNotFoundException(
                "La AsignacionEquipo con id " + asignacionEquipoId + " no tiene cirugía asociada");
        }

        asign.setCirugia(null);
        if (cirugia.getAsignacionesequipos() != null) {
            cirugia.getAsignacionesequipos().remove(asign);
        }

        log.info("Eliminada asociación de cirugía id={} con asignación-equipo id={}", cirugia.getId(), asignacionEquipoId);
    }
}

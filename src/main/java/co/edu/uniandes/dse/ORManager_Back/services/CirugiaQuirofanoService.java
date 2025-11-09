
package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.QuirofanoRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service

public class CirugiaQuirofanoService {

    @Autowired
    private CirugiaRepository cirugiaRepository;

    @Autowired
    private QuirofanoRepository quirofanoRepository;

    /**
     * Asociar un quirofano a una cirugia
     */
    @Transactional
    public QuirofanoEntity addQuirofano(Long cirugiaId, Long quirofanoId) throws EntityNotFoundException {
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        Optional<QuirofanoEntity> quirofanoEntity = quirofanoRepository.findById(quirofanoId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");
        if (quirofanoEntity.isEmpty())
            throw new EntityNotFoundException("Quirofano no encontrado");
        cirugiaEntity.get().setQuirofano(quirofanoEntity.get());
        log.info("Termina proceso de asociar el quirofano con id = {0} a la cirugia con id = {1}", quirofanoId, cirugiaId);
        return quirofanoEntity.get();
    }


    /**
     * Obtener el quirofano de una cirugia
     */

    @Transactional
    public QuirofanoEntity getQuirofano(Long cirugiaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el quirofano de la cirugia con id = {0}", cirugiaId);
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");
        if (cirugiaEntity.get().getQuirofano() == null)
            throw new EntityNotFoundException("La cirugia no tiene un quirofano asociado");
        log.info("Termina proceso de consultar el quirofano de la cirugia con id = {0}", cirugiaId);
        return cirugiaEntity.get().getQuirofano();
    }


    /**
     * Remplazar el quirofano de una cirugia
     */ 
    @Transactional
    public QuirofanoEntity replaceQuirofano(Long cirugiaId, Long quirofanoId) throws EntityNotFoundException {
        log.info("Inicia proceso de reemplazar el quirofano de la cirugia con id = {0}", cirugiaId);
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");
        Optional<QuirofanoEntity> quirofanoEntity = quirofanoRepository.findById(quirofanoId);
        if (quirofanoEntity.isEmpty())
            throw new EntityNotFoundException("Quirofano no encontrado");
        cirugiaEntity.get().setQuirofano(quirofanoEntity.get());
        log.info("Termina proceso de reemplazar el quirofano de la cirugia con id = {0}", cirugiaId);
        return quirofanoEntity.get();
    } 
    
    @Transactional
	public void removeQuirofano(Long quirofanoId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar el quirofano con id = {0}", quirofanoId);
		Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(quirofanoId);
		if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");

		if (cirugiaEntity.get().getQuirofano() == null) {
			throw new EntityNotFoundException("El quirofano no tiene cirugía asociada");
		}
		Optional<QuirofanoEntity> quirofanoEntity = quirofanoRepository.findById(cirugiaEntity.get().getQuirofano().getId());

		quirofanoEntity.ifPresent(quirofano -> {
			cirugiaEntity.get().setQuirofano(null);
            quirofano.getCirugias().remove(cirugiaEntity.get());
		});

		log.info("Termina proceso de borrar el quirofano con id = " + quirofanoId);
	}
}
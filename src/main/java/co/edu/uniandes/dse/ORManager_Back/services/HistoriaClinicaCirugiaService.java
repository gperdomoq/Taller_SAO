package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.Optional;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.HistoriaClinicaRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service

public class HistoriaClinicaCirugiaService {

    @Autowired
    private CirugiaRepository cirugiaRepository;
    @Autowired
    private HistoriaClinicaRepository historiaClinicaRepository;
    /**
     * Agregar una cirugia a un historiaClinica
     */
    @Transactional
    public CirugiaEntity addCirugia(Long historiaClinicaId, Long cirugiaId) throws EntityNotFoundException {
        Optional<HistoriaClinicaEntity> historiaClinicaEntity = historiaClinicaRepository.findById(historiaClinicaId);
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (historiaClinicaEntity.isEmpty())
            throw new EntityNotFoundException("HistoriaClinica no encontrado");
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");
        cirugiaEntity.get().getHistoriasclinicas().add(historiaClinicaEntity.get());
        log.info("Termina proceso de asociar la cirugia con id = {0} al historiaClinica con id = {1}", cirugiaId, historiaClinicaId);
        return cirugiaEntity.get();
    }
    /**
     * Obtener una cirugia por medio historiaClinica
     */
    @Transactional
    public CirugiaEntity getCirugia(Long historiaClinicaId) throws EntityNotFoundException {
        Optional<HistoriaClinicaEntity> historiaClinicaEntity = historiaClinicaRepository.findById(historiaClinicaId);
        if (historiaClinicaEntity.isEmpty())
            throw new EntityNotFoundException("HistoriaClinica no encontrado");
        return historiaClinicaEntity.get().getCirugia();
    }


    
    /**
     *remplazar las cirugias de un historiaClinica
     */
    @Transactional
	public CirugiaEntity replaceCirugia(Long historiaClinicaId, Long cirugiaId) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar el autor del premio premio con id = {0}", historiaClinicaId);
		Optional<CirugiaEntity> autorEntity = cirugiaRepository.findById(cirugiaId);
		if (autorEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");

		Optional<HistoriaClinicaEntity> historiaClinicaEntity = historiaClinicaRepository.findById(historiaClinicaId);
		if (historiaClinicaEntity.isEmpty())
            throw new EntityNotFoundException("HistoriaClinica no encontrado");

		historiaClinicaEntity.get().setCirugia(autorEntity.get());
		log.info("Termina proceso de asociar el autor con id = {0} al premio con id = " + historiaClinicaId, cirugiaId);
		return autorEntity.get();
	}
    /**
     * Borrar la cirugia de un historiaClinica
     */

    @Transactional
	public void removeCirugia(Long historiaClinicaId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar el autor del premio con id = {0}", historiaClinicaId);
		Optional<HistoriaClinicaEntity> historiaClinicaEntity = historiaClinicaRepository.findById(historiaClinicaId);
		if (historiaClinicaEntity.isEmpty())
            throw new EntityNotFoundException("HistoriaClinica no encontrado");

		if (historiaClinicaEntity.get().getCirugia() == null) {
			throw new EntityNotFoundException("El premio no tiene autor");
		}
		Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(historiaClinicaEntity.get().getCirugia().getId());

		cirugiaEntity.ifPresent(cirugia -> {
			historiaClinicaEntity.get().setCirugia(null);
			cirugia.getHistoriasclinicas().remove(historiaClinicaEntity.get());
		});

		log.info("Termina proceso de borrar el autor del premio con id = " + historiaClinicaId);
	}
    
}

package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.Optional;
import java.util.List;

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

public class QuirofanoCirugiaService {

    @Autowired
    private CirugiaRepository cirugiaRepository;

    @Autowired
    private QuirofanoRepository quirofanoRepository;

    /**
     * Asociar una cirugia a un quirofano
     */
    @Transactional
    public CirugiaEntity addCirugia(Long quirofanoId, Long cirugiaId) throws EntityNotFoundException {
        Optional<QuirofanoEntity> quirofanoEntity = quirofanoRepository.findById(quirofanoId);
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (quirofanoEntity.isEmpty())
            throw new EntityNotFoundException("Quirofano no encontrado");
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");
        cirugiaEntity.get().setQuirofano(quirofanoEntity.get());
        log.info("Termina proceso de asociar la cirugia con id = {0} al quirofano con id = {1}", cirugiaId, quirofanoId);
        return cirugiaEntity.get();
    }

    
    /**
     * Obtener todas las cirugias de un quirofano
     */

    
    @Transactional
    public List<CirugiaEntity> getCirugias(Long quirofanoId) throws EntityNotFoundException {
        Optional<QuirofanoEntity> quirofanoEntity = quirofanoRepository.findById(quirofanoId);
        if (quirofanoEntity.isEmpty())
            throw new EntityNotFoundException("Inventario no encontrado");
        return quirofanoEntity.get().getCirugias();
    }

    /**
     * Obtener una cirugia de un quirofano
     */

    @Transactional
    public CirugiaEntity getCirugia(Long quirofanoId, Long cirugiaId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar la cirugia con id = {0} del quirofano con id = {1}", cirugiaId, quirofanoId);
        Optional<QuirofanoEntity> quirofanoEntity = quirofanoRepository.findById(quirofanoId);
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (quirofanoEntity.isEmpty())
            throw new EntityNotFoundException("Quirofano no encontrado");
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException("Cirugia no encontrada");
        if (!cirugiaEntity.get().getQuirofano().getId().equals(quirofanoEntity.get().getId()))
            throw new EntityNotFoundException("La cirugia no está asociada al quirofano");
        log.info("Termina proceso de consultar la cirugia con id = {0} del quirofano con id = {1}", cirugiaId, quirofanoId);
        return cirugiaEntity.get();
    }
     


    /**
     * Remplazar la cirugia de un quirofano
     */ 
    @Transactional
    public List<CirugiaEntity> replaceCirugias(Long quirofanoId, List<CirugiaEntity> cirugias) throws EntityNotFoundException {
        log.info("Inicia proceso de reemplazar las cirugias del quirofano con id = {0}", quirofanoId);
        Optional<QuirofanoEntity> quirofanoEntity = quirofanoRepository.findById(quirofanoId);
        if (quirofanoEntity.isEmpty())
            throw new EntityNotFoundException("Quirofano no encontrado");
        for (CirugiaEntity cirugia : cirugias) {
            Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugia.getId());
            if (cirugiaEntity.isEmpty())
                throw new EntityNotFoundException("Cirugia no encontrada");
            cirugiaEntity.get().setQuirofano(quirofanoEntity.get());
        }
        quirofanoEntity.get().setCirugias(cirugias);
        log.info("Termina proceso de reemplazar las cirugias del quirofano con id = {0}", quirofanoId);
        return quirofanoEntity.get().getCirugias();
    }    
       
}
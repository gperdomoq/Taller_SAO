package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class CirugiaSolicitudInsumoService {

    @Autowired
    private CirugiaRepository cirugiaRepository;

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;


    String mensajeCirugia = "Cirugía no encontrada";
    String mensajeInsumo = "Solicitud de insumo no encontrada";
    
    /**
     * Asocia una solicitud a una cirugía.
     */
    @Transactional
    public SolicitudInsumoEntity addSolicitudInsumo(Long cirugiaId, Long solicitudId)
            throws EntityNotFoundException, IllegalOperationException {
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(mensajeCirugia);
        Optional<SolicitudInsumoEntity> solicitudEntity = solicitudInsumoRepository.findById(solicitudId);
        if (solicitudEntity.isEmpty())
            throw new EntityNotFoundException(mensajeInsumo);
        SolicitudInsumoEntity solicitud = solicitudEntity.get();
        CirugiaEntity cirugia = cirugiaEntity.get();
        // Validar si ya estaba asociada
        if (cirugia.getSolicitudesinsumos().contains(solicitud)) {
            throw new IllegalOperationException("La solicitud ya está asociada a la cirugía");
        }

        cirugia.getSolicitudesinsumos().add(solicitud);
        solicitud.setCirugia(cirugia);
        return solicitud;
    }


    /**
     * Obtiene las solicitudes de una cirugía.
     */
    @Transactional
    public List<SolicitudInsumoEntity> getSolicitudes(Long cirugiaId) throws EntityNotFoundException {
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(mensajeCirugia);
        return cirugiaEntity.get().getSolicitudesinsumos();
    }

    /**
     * Obtiene una solicitud de una cirugía.
     */
    @Transactional
    public SolicitudInsumoEntity getSolicitud(Long cirugiaId, Long solicitudId) throws EntityNotFoundException {
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(mensajeCirugia);
        Optional<SolicitudInsumoEntity> solicitudEntity = solicitudInsumoRepository.findById(solicitudId);
        if (solicitudEntity.isEmpty())
            throw new EntityNotFoundException(mensajeInsumo);
        CirugiaEntity cirugia = cirugiaEntity.get();
        SolicitudInsumoEntity solicitud = solicitudEntity.get();
        if (!cirugia.getSolicitudesinsumos().contains(solicitud))
            throw new EntityNotFoundException("La solicitud no está asociada a la cirugía");
        return solicitud;
    }

    /**
     * Reemplazar todas las solicitudes de una cirugía.
     */
    @Transactional
    public List<SolicitudInsumoEntity> replaceSolicitudes(Long cirugiaId, List<SolicitudInsumoEntity> solicitudes)
            throws EntityNotFoundException {
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(mensajeCirugia);
        CirugiaEntity cirugia = cirugiaEntity.get();
        for (SolicitudInsumoEntity old : new ArrayList<>(cirugia.getSolicitudesinsumos())) {
            old.setCirugia(null);
        }
        cirugia.getSolicitudesinsumos().clear();
        for (SolicitudInsumoEntity s : solicitudes) {
            s.setCirugia(cirugia);
        }
        cirugia.getSolicitudesinsumos().addAll(solicitudes);

        return cirugiaRepository.save(cirugia).getSolicitudesinsumos();
    }

    /**
     * Eliminar la relación entre cirugía y una solicitud.
     */
    @Transactional
    public void removeSolicitud(Long cirugiaId, Long solicitudId) throws EntityNotFoundException {
        Optional<CirugiaEntity> cirugiaEntity = cirugiaRepository.findById(cirugiaId);
        if (cirugiaEntity.isEmpty())
            throw new EntityNotFoundException(mensajeCirugia);
        Optional<SolicitudInsumoEntity> solicitudEntity = solicitudInsumoRepository.findById(solicitudId);
        if (solicitudEntity.isEmpty())
            throw new EntityNotFoundException(mensajeInsumo);
        CirugiaEntity cirugia = cirugiaEntity.get();
        SolicitudInsumoEntity solicitud = solicitudEntity.get();
        cirugia.getSolicitudesinsumos().remove(solicitud);
        solicitud.setCirugia(null);
    }
}
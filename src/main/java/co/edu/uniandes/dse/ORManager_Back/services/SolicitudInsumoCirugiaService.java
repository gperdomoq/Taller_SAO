package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class SolicitudInsumoCirugiaService {

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;

    @Autowired
    private CirugiaRepository cirugiaRepository;


    String mensajeInsumo = "Solicitud de insumo no encontrada";
    
    // Asociar una solicitud a una cirugía
    @Transactional
    public CirugiaEntity addCirugia(Long solicitudId, Long cirugiaId) throws EntityNotFoundException {
        Optional<SolicitudInsumoEntity> solicitud = solicitudInsumoRepository.findById(solicitudId);
        Optional<CirugiaEntity> cirugia = cirugiaRepository.findById(cirugiaId);

        if (solicitud.isEmpty())
            throw new EntityNotFoundException(mensajeInsumo);
        if (cirugia.isEmpty())
            throw new EntityNotFoundException("Cirugía no encontrada");

        solicitud.get().setCirugia(cirugia.get());
        cirugia.get().getSolicitudesinsumos().add(solicitud.get());
        return cirugia.get();
    }

    // Obtener la cirugía asociada a una solicitud
    @Transactional
    public CirugiaEntity getCirugia(Long solicitudId) throws EntityNotFoundException {
        Optional<SolicitudInsumoEntity> solicitud = solicitudInsumoRepository.findById(solicitudId);

        if (solicitud.isEmpty())
            throw new EntityNotFoundException(mensajeInsumo);

        return solicitud.get().getCirugia();
    }

    // Eliminar la cirugía asociada a una solicitud
    @Transactional
    public void removeCirugia(Long solicitudId) throws EntityNotFoundException {
        Optional<SolicitudInsumoEntity> solicitud = solicitudInsumoRepository.findById(solicitudId);

        if (solicitud.isEmpty())
            throw new EntityNotFoundException(mensajeInsumo);

        CirugiaEntity cirugia = solicitud.get().getCirugia();
        if (cirugia != null) {
            cirugia.getSolicitudesinsumos().remove(solicitud.get());
            solicitud.get().setCirugia(null);
        }
    }
}
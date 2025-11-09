package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.InventarioRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class SolicitudInsumoInventarioService {

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;

    @Autowired
    private InventarioRepository inventarioRepository;


    String mensajeSolicitud = "Solicitud no encontrada";

    /**
     * Asocia un inventario a una solicitud
     */
    @Transactional
    public InventarioEntity addInventario(Long solicitudId, Long inventarioId) throws EntityNotFoundException {
        SolicitudInsumoEntity solicitud = solicitudInsumoRepository.findById(solicitudId)
            .orElseThrow(() -> new EntityNotFoundException(mensajeSolicitud));
        InventarioEntity inventario = inventarioRepository.findById(inventarioId)
            .orElseThrow(() -> new EntityNotFoundException("Inventario no encontrado"));
        solicitud.setInventario(inventario);
        return inventario;
    }

    /**
     * Obtiene el inventario asociado a una solicitud
     */
    @Transactional
    public InventarioEntity getInventario(Long solicitudId) throws EntityNotFoundException {
        SolicitudInsumoEntity solicitud = solicitudInsumoRepository.findById(solicitudId)
            .orElseThrow(() -> new EntityNotFoundException(mensajeSolicitud));
        return solicitud.getInventario();
    }

    /**
     * Elimina la relación entre solicitud e inventario
     */
    @Transactional
    public void removeInventario(Long solicitudId) throws EntityNotFoundException {
        SolicitudInsumoEntity solicitud = solicitudInsumoRepository.findById(solicitudId)
            .orElseThrow(() -> new EntityNotFoundException(mensajeSolicitud));
        solicitud.setInventario(null);
    }
}
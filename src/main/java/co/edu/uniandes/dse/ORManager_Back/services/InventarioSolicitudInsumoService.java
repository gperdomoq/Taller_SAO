package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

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
public class InventarioSolicitudInsumoService {

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;


    String mensajeInventario = "Inventario no encontrado";
    
    /**
     * Asocia una solicitud a un inventario
     */
    @Transactional
    public SolicitudInsumoEntity addSolicitud(Long inventarioId, Long solicitudId) throws EntityNotFoundException {
        InventarioEntity inventario = inventarioRepository.findById(inventarioId)
            .orElseThrow(() -> new EntityNotFoundException(mensajeInventario));

        SolicitudInsumoEntity solicitud = solicitudInsumoRepository.findById(solicitudId)
            .orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada"));

        solicitud.setInventario(inventario);
        return solicitud;
    }

    /**
     * Obtiene todas las solicitudes de un inventario
     */
    @Transactional
    public List<SolicitudInsumoEntity> getSolicitudes(Long inventarioId) throws EntityNotFoundException {
        InventarioEntity inventario = inventarioRepository.findById(inventarioId)
            .orElseThrow(() -> new EntityNotFoundException(mensajeInventario));
        return inventario.getSolicitudesInsumo();
    }

    /**
     * Reemplaza las solicitudes de un inventario
     */
    @Transactional
    public List<SolicitudInsumoEntity> replaceSolicitudes(Long inventarioId, List<SolicitudInsumoEntity> solicitudes)
            throws EntityNotFoundException {
        InventarioEntity inventario = inventarioRepository.findById(inventarioId)
            .orElseThrow(() -> new EntityNotFoundException(mensajeInventario));
        inventario.setSolicitudesInsumo(solicitudes);
        return inventario.getSolicitudesInsumo();
    }

    /**
     * Elimina una solicitud de un inventario
     */
    @Transactional
    public void removeSolicitud(Long inventarioId, Long solicitudId) throws EntityNotFoundException {
        InventarioEntity inventario = inventarioRepository.findById(inventarioId)
            .orElseThrow(() -> new EntityNotFoundException(mensajeInventario));

        SolicitudInsumoEntity solicitud = solicitudInsumoRepository.findById(solicitudId)
            .orElseThrow(() -> new EntityNotFoundException("Solicitud no encontrada"));

        inventario.getSolicitudesInsumo().remove(solicitud);
        solicitud.setInventario(null);
    }
}
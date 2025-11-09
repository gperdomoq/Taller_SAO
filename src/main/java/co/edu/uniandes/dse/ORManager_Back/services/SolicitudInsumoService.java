package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;

import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class SolicitudInsumoService {

    @Autowired
    private SolicitudInsumoRepository solicitudInsumoRepository;


    /**
     * Crear nueva solicitud de insumo
     */
    public SolicitudInsumoEntity createSolicitudInsumo(SolicitudInsumoEntity solicitud) {
        return solicitudInsumoRepository.save(solicitud);
    }

    /**
     * Listar todas las solicitudes en el inventario
     */
    public List<SolicitudInsumoEntity> getSolicitudesInsumo() {
        return solicitudInsumoRepository.findAll();
    }

    /**
     * Buscar solicitud por ID
     */
    public Optional<SolicitudInsumoEntity> getSolicitudInsumo(Long id) {
        return solicitudInsumoRepository.findById(id);
    }

    /**
     * Buscar solicitudes por tipo de insumo
     */
    public List<SolicitudInsumoEntity> buscarPorTipoInsumo(String tipoInsumo) {
        return solicitudInsumoRepository.findByTipoInsumo(tipoInsumo);
    }

    /**
     * Buscar solicitudes según cantidad pedida mayor a X
     */
    public List<SolicitudInsumoEntity> buscarPorCantidadMayorA(int cantidad) {
        return solicitudInsumoRepository.findByCantidadGreaterThan(cantidad);
    }

    /**
     * Buscar solicitudes por estado
     */
    public List<SolicitudInsumoEntity> buscarPorEstado(String estado) {
    SolicitudInsumoEntity.ESTADOSOLICITUD estadoEnum = 
        SolicitudInsumoEntity.ESTADOSOLICITUD.valueOf(estado.toUpperCase());
    return solicitudInsumoRepository.findByEstado(estadoEnum);
    }

    /**
     * Actualizar una solicitud existente
     */
    public SolicitudInsumoEntity updateSolicitudInsumo(Long id, SolicitudInsumoEntity solicitudActualizada) {
        if (solicitudInsumoRepository.existsById(id)) {
            solicitudActualizada.setId(id);
            return solicitudInsumoRepository.save(solicitudActualizada);
        }
        return null;
    }

    /**
     * Eliminar una solicitud
     */
    public void eliminarSolicitud(Long id) {
        solicitudInsumoRepository.deleteById(id);
    }
}
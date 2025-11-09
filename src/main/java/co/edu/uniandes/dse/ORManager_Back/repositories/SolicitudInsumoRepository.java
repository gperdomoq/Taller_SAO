package co.edu.uniandes.dse.ORManager_Back.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

import co.edu.uniandes.dse.ORManager_Back.entities.SolicitudInsumoEntity;

@Repository

public interface SolicitudInsumoRepository extends JpaRepository<SolicitudInsumoEntity, Long> {

    // Buscar solicitudes por tipo de insumo solicitado
    List<SolicitudInsumoEntity> findByTipoInsumo(String tipoInsumo);

    // Buscar solicitudes con cantidad mayor a la disponible
    List<SolicitudInsumoEntity> findByCantidadGreaterThan(int cantidad);

    // Buscar solicitudes por estado (ej: PENDIENTE, APROBADA, RECHAZADA)
    List<SolicitudInsumoEntity> findByEstado(SolicitudInsumoEntity.ESTADOSOLICITUD  estado);
    
}

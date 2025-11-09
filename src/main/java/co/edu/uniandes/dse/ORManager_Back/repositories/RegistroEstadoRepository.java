package co.edu.uniandes.dse.ORManager_Back.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;

@Repository
public interface RegistroEstadoRepository extends JpaRepository<RegistroEstadoEntity, Long> {
     // Historial ordenado por fecha ASC
    List<RegistroEstadoEntity> findByCirugia_IdOrderByFechaAsc(Long cirugiaId);

    // Último estado registrado (por fecha)
    Optional<RegistroEstadoEntity> findTopByCirugia_IdOrderByFechaDesc(Long cirugiaId);

    // Cuántos registros tiene una cirugía
    long countByCirugia_Id(Long cirugiaId);
}
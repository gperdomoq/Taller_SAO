package co.edu.uniandes.dse.ORManager_Back.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;

@Repository
public interface EquipoRepository extends JpaRepository<EquipoEntity, Long>{
    Optional<EquipoEntity> findByCodigoInventario(String codigoInventario);
    List<EquipoEntity> findByNombre(String nombre);
    List<EquipoEntity> findByNombreContainingIgnoreCase(String nombre);
    List<EquipoEntity> findByNombreContainingIgnoreCaseOrTipoContainingIgnoreCase(String nombre, String tipo);

}

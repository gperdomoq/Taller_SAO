package co.edu.uniandes.dse.ORManager_Back.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import co.edu.uniandes.dse.ORManager_Back.entities.InsumoEntity;

@Repository
public interface InsumoRepository extends JpaRepository<InsumoEntity, Long> {

    List<InsumoEntity> findByInventarioId(Long inventarioId);

}
package co.edu.uniandes.dse.ORManager_Back.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.ORManager_Back.entities.AlertaConflictoEntity;

@Repository
public interface AlertaConflictoRepository extends JpaRepository<AlertaConflictoEntity, Long>{
    
}

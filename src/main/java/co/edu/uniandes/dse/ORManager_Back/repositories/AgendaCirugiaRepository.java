package co.edu.uniandes.dse.ORManager_Back.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import co.edu.uniandes.dse.ORManager_Back.entities.AgendaCirugiaEntity;

@Repository
public interface AgendaCirugiaRepository extends JpaRepository<AgendaCirugiaEntity, Long> {
    
}
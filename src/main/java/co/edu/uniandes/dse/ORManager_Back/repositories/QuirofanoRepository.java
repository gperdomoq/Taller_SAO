package co.edu.uniandes.dse.ORManager_Back.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.ORManager_Back.entities.QuirofanoEntity;

@Repository
public interface QuirofanoRepository extends JpaRepository<QuirofanoEntity, Long>{
    Optional<QuirofanoEntity> findByNombre(String nombre);
}

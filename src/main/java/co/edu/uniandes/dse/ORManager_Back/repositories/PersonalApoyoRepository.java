package co.edu.uniandes.dse.ORManager_Back.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.ORManager_Back.entities.PersonalApoyoEntity;

@Repository
public interface PersonalApoyoRepository extends JpaRepository<PersonalApoyoEntity, Long>{
    Optional<PersonalApoyoEntity> findByNombreAndContacto(String nombre, String contacto);
}
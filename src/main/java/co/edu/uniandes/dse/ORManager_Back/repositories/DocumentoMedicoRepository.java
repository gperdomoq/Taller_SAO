package co.edu.uniandes.dse.ORManager_Back.repositories;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import co.edu.uniandes.dse.ORManager_Back.entities.DocumentoMedicoEntity;

@Repository
public interface DocumentoMedicoRepository extends JpaRepository<DocumentoMedicoEntity, Long> {
     // Traer documentos por cirugía sin usar la colección
    List<DocumentoMedicoEntity> findByCirugia_Id(Long cirugiaId);
}
package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.ProtesisEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.ProtesisRepository;

import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class ProtesisService {

    @Autowired
    private ProtesisRepository protesisRepository;

    String mensajeProtesis = "Prótesis no encontrada";

    // Crear prótesis
    public ProtesisEntity createProtesis(ProtesisEntity protesis) {
        return protesisRepository.save(protesis);
    }

    // Obtener todas las prótesis
    public List<ProtesisEntity> getProtesis() {
        return protesisRepository.findAll();
    }

    // Obtener prótesis por id
    public ProtesisEntity getProtesis(Long id) throws EntityNotFoundException {
        Optional<ProtesisEntity> protesis = protesisRepository.findById(id);
        if (protesis.isEmpty()) {
            throw new EntityNotFoundException(mensajeProtesis);
        }
        return protesis.get();
    }

    // Actualizar prótesis
    public ProtesisEntity updateProtesis(Long id, ProtesisEntity protesis) throws EntityNotFoundException {
        if (!protesisRepository.existsById(id)) {
            throw new EntityNotFoundException(mensajeProtesis);
        }
        protesis.setId(id);
        return protesisRepository.save(protesis);
    }

    // Eliminar prótesis
    public void deleteProtesis(Long id) throws EntityNotFoundException {
        if (!protesisRepository.existsById(id)) {
            throw new EntityNotFoundException(mensajeProtesis);
        }
        protesisRepository.deleteById(id);
    }
}
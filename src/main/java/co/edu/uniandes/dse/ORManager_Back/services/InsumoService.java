package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.InsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.InsumoRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class InsumoService {

    @Autowired
    private InsumoRepository insumoRepository;


    String mensajeInsumo = "Insumo no encontrado";
    
    // Crear insumo
    public InsumoEntity createInsumo(InsumoEntity insumo) {
        return insumoRepository.save(insumo);
    }

    // Obtener todos los insumos
    public List<InsumoEntity> getInsumos() {
        return insumoRepository.findAll();
    }

    // Buscar insumo por id
    public InsumoEntity getInsumo(Long id) throws EntityNotFoundException {
        Optional<InsumoEntity> insumo = insumoRepository.findById(id);
        if (insumo.isEmpty()) {
            throw new EntityNotFoundException(mensajeInsumo);
        }
        return insumo.get();
    }

    // Obtener insumos por inventario
    public List<InsumoEntity> getInsumosPorInventario(Long inventarioId) {
        return insumoRepository.findByInventarioId(inventarioId);
    }


    // Actualizar insumo
    public InsumoEntity updateInsumo(Long id, InsumoEntity insumo) throws EntityNotFoundException {
        if (!insumoRepository.existsById(id)) {
            throw new EntityNotFoundException(mensajeInsumo);
        }
        insumo.setId(id);
        return insumoRepository.save(insumo);
    }

    // Eliminar insumo
    public void deleteInsumo(Long id) throws EntityNotFoundException {
        if (!insumoRepository.existsById(id)) {
            throw new EntityNotFoundException(mensajeInsumo);
        }
        insumoRepository.deleteById(id);
    }
}
package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.InventarioRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.InsumoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.SolicitudInsumoRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class InventarioService {

    @Autowired
    InventarioRepository inventarioRepository;

    @Autowired
    InsumoRepository insumoRepository;

    @Autowired
    SolicitudInsumoRepository solicitudInsumoRepository;


    String menNo = " no existe";
    String menInv = "Inventario con id ";

    // Crear inventario (solo habrá uno)
    public InventarioEntity createInventario(InventarioEntity inventario) {
        return inventarioRepository.save(inventario);
    }

    // Obtener inventario único
    public InventarioEntity getInventario(Long id) throws EntityNotFoundException {
    return inventarioRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(menInv + id + menNo));
    }

    // Listar (en realidad solo debería haber uno)
    public List<InventarioEntity> getInventarios() {
        return inventarioRepository.findAll();
    }

    // Actualizar inventario
    public InventarioEntity updateInventario(Long id, InventarioEntity updated) throws EntityNotFoundException {
    InventarioEntity entity = inventarioRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(menInv + id + menNo));
    entity.setCantidadDisponible(updated.getCantidadDisponible());
    return inventarioRepository.save(entity);
    }

    // Eliminar inventario (no común, pero por consistencia)
    public void deleteInventario(Long id) throws EntityNotFoundException {
    InventarioEntity entity = inventarioRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(menInv + id + menNo));

    inventarioRepository.delete(entity);
    }

    // Consultar cantidad disponible
    public int getCantidadDisponible() {
        return inventarioRepository.findAll().stream()
                .findFirst()
                .map(InventarioEntity::getCantidadDisponible)
                .orElse(0);
    }

}
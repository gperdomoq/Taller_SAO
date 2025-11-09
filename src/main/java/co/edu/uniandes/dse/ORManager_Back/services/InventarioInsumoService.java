package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.InsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.InventarioEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.InsumoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.InventarioRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class InventarioInsumoService {

    @Autowired
    private InventarioRepository inventarioRepository;

    @Autowired
    private InsumoRepository insumoRepository;


    String menInv = "Inventario no encontrado";

    /**
     * Asociar un insumo a un inventario
     */
    @Transactional
    public InsumoEntity addInsumo(Long inventarioId, Long insumoId) throws EntityNotFoundException {
        Optional<InventarioEntity> inventarioEntity = inventarioRepository.findById(inventarioId);
        Optional<InsumoEntity> insumoEntity = insumoRepository.findById(insumoId);
        if (inventarioEntity.isEmpty())
            throw new EntityNotFoundException(menInv);
        if (insumoEntity.isEmpty())
            throw new EntityNotFoundException("Insumo no encontrado");
        insumoEntity.get().setInventario(inventarioEntity.get());
        return insumoEntity.get();
    }

    /**
     * Obtener todos los insumos de un inventario
     */
    @Transactional
    public List<InsumoEntity> getInsumos(Long inventarioId) throws EntityNotFoundException {
        Optional<InventarioEntity> inventarioEntity = inventarioRepository.findById(inventarioId);
        if (inventarioEntity.isEmpty())
            throw new EntityNotFoundException(menInv);
        return inventarioEntity.get().getInsumos();
    }

    /**
     * Reemplazar insumos en un inventario
     */
    @Transactional
    public List<InsumoEntity> replaceInsumos(Long inventarioId, List<InsumoEntity> insumos)
            throws EntityNotFoundException {
        Optional<InventarioEntity> inventarioEntity = inventarioRepository.findById(inventarioId);
        if (inventarioEntity.isEmpty())
            throw new EntityNotFoundException(menInv);
        for (InsumoEntity insumo : insumos) {
            insumo.setInventario(inventarioEntity.get());
        }
        inventarioEntity.get().setInsumos(insumos);
        return inventarioEntity.get().getInsumos();
    }

    /**
     * Eliminar insumo de un inventario
     */
    @Transactional
    public void removeInsumo(Long inventarioId, Long insumoId) throws EntityNotFoundException {
        Optional<InventarioEntity> inventarioEntity = inventarioRepository.findById(inventarioId);
        Optional<InsumoEntity> insumoEntity = insumoRepository.findById(insumoId);
        if (inventarioEntity.isEmpty())
            throw new EntityNotFoundException(menInv);
        if (insumoEntity.isEmpty())
            throw new EntityNotFoundException("Insumo no encontrado");
        if (insumoEntity.get().getInventario() != null
                && insumoEntity.get().getInventario().equals(inventarioEntity.get())) {
            insumoEntity.get().setInventario(null);
        }
    }
}
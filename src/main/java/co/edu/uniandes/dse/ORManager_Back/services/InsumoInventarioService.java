package co.edu.uniandes.dse.ORManager_Back.services;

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
public class InsumoInventarioService {

    @Autowired
    private InsumoRepository insumoRepository;

    @Autowired
    private InventarioRepository inventarioRepository;


    String menIns = "Insumo no encontrado";
    
    /**
     * Asociar inventario a un insumo
     */
    @Transactional
    public InventarioEntity addInventario(Long insumoId, Long inventarioId) throws EntityNotFoundException {
        Optional<InsumoEntity> insumoEntity = insumoRepository.findById(insumoId);
        Optional<InventarioEntity> inventarioEntity = inventarioRepository.findById(inventarioId);

        if (insumoEntity.isEmpty())
            throw new EntityNotFoundException(menIns);

        if (inventarioEntity.isEmpty())
            throw new EntityNotFoundException("Inventario no encontrado");

        insumoEntity.get().setInventario(inventarioEntity.get());
        return inventarioEntity.get();
    }

    /**
     * Obtener inventario de un insumo
     */
    @Transactional
    public InventarioEntity getInventario(Long insumoId) throws EntityNotFoundException {
        Optional<InsumoEntity> insumoEntity = insumoRepository.findById(insumoId);
        if (insumoEntity.isEmpty())
            throw new EntityNotFoundException(menIns);

        return insumoEntity.get().getInventario();
    }

    /**
     * Remover inventario de un insumo
     */
    @Transactional
    public void removeInventario(Long insumoId) throws EntityNotFoundException {
        Optional<InsumoEntity> insumoEntity = insumoRepository.findById(insumoId);
        if (insumoEntity.isEmpty())
            throw new EntityNotFoundException(menIns);

        insumoEntity.get().setInventario(null);
    }
}
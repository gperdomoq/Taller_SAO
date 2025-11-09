package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.MaquinaInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.MaquinaInsumoRepository;

import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class MaquinaInsumoService {

    @Autowired
    private MaquinaInsumoRepository maquinaInsumoRepository;


    // Crear máquina
    @Transactional
    public MaquinaInsumoEntity createMaquinaInsumo(MaquinaInsumoEntity maquina) {
        return maquinaInsumoRepository.save(maquina);
    }

    // Obtener todas las máquinas
    public List<MaquinaInsumoEntity> getMaquinasInsumo() {
        return maquinaInsumoRepository.findAll();
    }

    // Obtener por id
    public Optional<MaquinaInsumoEntity> getMaquinaInsumo(Long id) {
        return maquinaInsumoRepository.findById(id);
    }

    // Actualizar una máquina
    @Transactional
    public MaquinaInsumoEntity updateMaquinaInsumo(Long id, MaquinaInsumoEntity maquina) {
        maquina.setId(id);
        return maquinaInsumoRepository.save(maquina);
    }

    // Eliminar una máquina
    @Transactional
    public void deleteMaquinaInsumo(Long id) {
        maquinaInsumoRepository.deleteById(id);
    }
}
package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.IndicadorEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.IndicadorRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class IndicadorService {

    @Autowired
    private IndicadorRepository indicadorRepository;

    /**
     * Crear una nueva cirugía
     */
    @Transactional
    public IndicadorEntity createIndicador(IndicadorEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de una cirugía");

        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre es obligatorio");
        if (entity.getDescripcion() == null || entity.getDescripcion().isEmpty())
            throw new IllegalOperationException("La descripción es obligatoria");
        if (entity.getValor() == null || entity.getDescripcion().isEmpty())  
            throw new IllegalOperationException("El valor es obligatorio");
        if (entity.getPeriodo() == null)
            throw new IllegalOperationException("El periodo es obligatorio");

        log.info("Termina proceso de creación de un indicador");
        return indicadorRepository.save(entity);
    }

    /**
     * Obtener todos los indicadores
     */
    @Transactional
    public List<IndicadorEntity> getIndicadores() {
        log.info("Inicia proceso de consultar todos los indicadores");
        return indicadorRepository.findAll();
    }

    /**
     * Buscar un indicador por ID
     */
    @Transactional
    public IndicadorEntity getIndicador(Long indicadorId) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el indicador con id = {}", indicadorId);
        return indicadorRepository.findById(indicadorId)
                .orElseThrow(() -> new EntityNotFoundException("Indicador no encontrado"));
    } // <-- faltaba esta llave

    @Transactional
    public IndicadorEntity updateIndicador(Long indicadorId, IndicadorEntity indicador)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el indicador con id = {}", indicadorId);

        indicadorRepository.findById(indicadorId)
                .orElseThrow(() -> new EntityNotFoundException("Indicador no encontrada"));

        if (indicador.getNombre() == null || indicador.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre es obligatorio");
        if (indicador.getDescripcion() == null || indicador.getDescripcion().isEmpty())
            throw new IllegalOperationException("La descripción es obligatoria");
        if (indicador.getValor() == null || indicador.getDescripcion().isEmpty())  
            throw new IllegalOperationException("El valor es obligatorio");
        if (indicador.getPeriodo() == null)
            throw new IllegalOperationException("El periodo es obligatorio");

        indicador.setId(indicadorId);
        return indicadorRepository.save(indicador);
    }

    @Transactional
    public void deleteIndicador(Long indicadorId) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar la cirugía con id = {}", indicadorId);

        if (!indicadorRepository.existsById(indicadorId))
            throw new EntityNotFoundException("Cirugía no encontrada");

        indicadorRepository.deleteById(indicadorId);
    }
}

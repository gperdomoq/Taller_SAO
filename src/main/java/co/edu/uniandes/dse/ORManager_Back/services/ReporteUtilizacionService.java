package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.ReporteUtilizacionEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.ReporteUtilizacionRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ReporteUtilizacionService {

    @Autowired
    private ReporteUtilizacionRepository reporteUtilizacionRepository;

    /**
     * Crear una nueva cirugía
     */
    @Transactional
    public ReporteUtilizacionEntity createReporteUtilizacion(ReporteUtilizacionEntity reporte) throws IllegalOperationException {
        log.info("Inicia proceso de creación de un reporte");

        if (reporte.getFechaGeneracion() == null)
            throw new IllegalOperationException("La fecha de generación es obligatoria");
        if (reporte.getRango() == null || reporte.getRango().isEmpty())
            throw new IllegalOperationException("El rango es obligatorio");

        log.info("Termina proceso de creación de un reporte");
        return reporteUtilizacionRepository.save(reporte);
    }

    /**
     * Obtener todos los indicadores
     */
    @Transactional
    public List<ReporteUtilizacionEntity> getReportes() {
        log.info("Inicia proceso de consultar todos los reportes");
        return reporteUtilizacionRepository.findAll();
    }

    /**
     * Buscar un indicador por ID
     */
    @Transactional
    public ReporteUtilizacionEntity getReporte(Long Id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el reporte con id = {}", Id);
        return reporteUtilizacionRepository.findById(Id)
                .orElseThrow(() -> new EntityNotFoundException("Reporte no encontrado"));
    } 

    @Transactional
    public ReporteUtilizacionEntity updateReporte(Long Id, ReporteUtilizacionEntity reporte)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el indicador con id = {}", Id);

        reporteUtilizacionRepository.findById(Id)
                .orElseThrow(() -> new EntityNotFoundException("Reporte no encontrado"));

        if (reporte.getFechaGeneracion() == null)
            throw new IllegalOperationException("La fecha de generación es obligatoria");
        if (reporte.getRango() == null || reporte.getRango().isEmpty())
            throw new IllegalOperationException("El rango es obligatorio");
            
        return reporteUtilizacionRepository.save(reporte);
    }

    @Transactional
    public void deleteReporte(Long Id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar el reporte con id = {}", Id);

        if (!reporteUtilizacionRepository.existsById(Id))
            throw new EntityNotFoundException("Reporte no encontrada");

        reporteUtilizacionRepository.deleteById(Id);
    }
}

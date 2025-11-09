package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.Optional;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.ReporteUtilizacionEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.IndicadorEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.ReporteUtilizacionRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.IndicadorRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service

public class IndicadorReporteUtilizacionService {

    @Autowired
    private ReporteUtilizacionRepository reporteUtilizacionRepository;
    @Autowired
    private IndicadorRepository indicadorRepository;
    /**
     * Agregar una reporteUtilizacion a un indicador
     */
    @Transactional
    public ReporteUtilizacionEntity addReporteUtilizacion(Long indicadorId, Long reporteUtilizacionId) throws EntityNotFoundException {
        Optional<IndicadorEntity> indicadorEntity = indicadorRepository.findById(indicadorId);
        Optional<ReporteUtilizacionEntity> reporteUtilizacionEntity = reporteUtilizacionRepository.findById(reporteUtilizacionId);
        if (indicadorEntity.isEmpty())
            throw new EntityNotFoundException("Indicador no encontrado");
        if (reporteUtilizacionEntity.isEmpty())
            throw new EntityNotFoundException("ReporteUtilizacion no encontrada");
        reporteUtilizacionEntity.get().getIndicadores().add(indicadorEntity.get());
        log.info("Termina proceso de asociar la reporteUtilizacion con id = {0} al indicador con id = {1}", reporteUtilizacionId, indicadorId);
        return reporteUtilizacionEntity.get();
    }
    /**
     * Obtener una reporteUtilizacion por medio indicador
     */
    @Transactional
    public ReporteUtilizacionEntity getReporteUtilizacion(Long indicadorId) throws EntityNotFoundException {
        Optional<IndicadorEntity> indicadorEntity = indicadorRepository.findById(indicadorId);
        if (indicadorEntity.isEmpty())
            throw new EntityNotFoundException("Indicador no encontrado");
        return indicadorEntity.get().getReporte();
    }


    
    /**
     *remplazar las reporteUtilizacions de un indicador
     */
    @Transactional
	public ReporteUtilizacionEntity replaceReporteUtilizacion(Long indicadorId, Long reporteUtilizacionId) throws EntityNotFoundException {
		log.info("Inicia proceso de actualizar el autor del premio premio con id = {0}", indicadorId);
		Optional<ReporteUtilizacionEntity> autorEntity = reporteUtilizacionRepository.findById(reporteUtilizacionId);
		if (autorEntity.isEmpty())
            throw new EntityNotFoundException("ReporteUtilizacion no encontrada");

		Optional<IndicadorEntity> indicadorEntity = indicadorRepository.findById(indicadorId);
		if (indicadorEntity.isEmpty())
            throw new EntityNotFoundException("Indicador no encontrado");

		indicadorEntity.get().setReporte(autorEntity.get());
		log.info("Termina proceso de asociar el autor con id = {0} al premio con id = " + indicadorId, reporteUtilizacionId);
		return autorEntity.get();
	}
    /**
     * Borrar la reporteUtilizacion de un indicador
     */

    @Transactional
	public void removeReporteUtilizacion(Long indicadorId) throws EntityNotFoundException {
		log.info("Inicia proceso de borrar el autor del premio con id = {0}", indicadorId);
		Optional<IndicadorEntity> indicadorEntity = indicadorRepository.findById(indicadorId);
		if (indicadorEntity.isEmpty())
            throw new EntityNotFoundException("Indicador no encontrado");

		if (indicadorEntity.get().getReporte() == null) {
			throw new EntityNotFoundException("El premio no tiene autor");
		}
		Optional<ReporteUtilizacionEntity> reporteUtilizacionEntity = reporteUtilizacionRepository.findById(indicadorEntity.get().getReporte().getId());

		reporteUtilizacionEntity.ifPresent(reporteUtilizacion -> {
			indicadorEntity.get().setReporte(null);
			reporteUtilizacion.getIndicadores().remove(indicadorEntity.get());
		});

		log.info("Termina proceso de borrar el autor del premio con id = " + indicadorId);
	}
    
}

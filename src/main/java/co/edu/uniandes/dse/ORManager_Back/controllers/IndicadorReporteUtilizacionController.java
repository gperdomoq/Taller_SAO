package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.modelmapper.ModelMapper;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.IndicadorReporteUtilizacionService;
import co.edu.uniandes.dse.ORManager_Back.dto.ReporteUtilizacionDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.ReporteUtilizacionEntity;

@RestController
@RequestMapping("/indicadores")
public class IndicadorReporteUtilizacionController{

    @Autowired
    private IndicadorReporteUtilizacionService indicadorService;

    @Autowired
    private ModelMapper modelMapper;


    @PostMapping(value = "/{indicadorId}/reporteUtilizacion/{reporteUtilizacionId}")
    public ReporteUtilizacionDTO addReporteUtilizacion(@PathVariable Long indicadorId, @PathVariable Long reporteUtilizacionId) throws EntityNotFoundException {
        ReporteUtilizacionEntity reporteUtilizacionEntity = indicadorService.addReporteUtilizacion(indicadorId, reporteUtilizacionId);
        return modelMapper.map(reporteUtilizacionEntity, ReporteUtilizacionDTO.class);
    }

    @PutMapping(value = "/{indicadorId}/reporteUtilizacion/{reporteUtilizacionId}")
    public ReporteUtilizacionDTO replaceReporteUtilizacion(@PathVariable Long indicadorId, @PathVariable Long reporteUtilizacionId) throws EntityNotFoundException {
        ReporteUtilizacionEntity reporteUtilizacionEntity = indicadorService.replaceReporteUtilizacion(indicadorId, reporteUtilizacionId);
        return modelMapper.map(reporteUtilizacionEntity, ReporteUtilizacionDTO.class);
    }

    @DeleteMapping(value = "/{indicadorId}/reporteUtilizacion/{reporteUtilizacionId}")
    public void removeReporteUtilizacion(@PathVariable Long reporteUtilizacionId) throws EntityNotFoundException {
        indicadorService.removeReporteUtilizacion(reporteUtilizacionId);
    }




}

package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.GetMapping;
import co.edu.uniandes.dse.ORManager_Back.services.ReporteUtilizacionService;

import java.util.List;

import org.modelmapper.ModelMapper;
import co.edu.uniandes.dse.ORManager_Back.dto.ReporteUtilizacionDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.ReporteUtilizacionEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;

@RestController
@RequestMapping("/reportesUtilizacion")
public class ReporteUtilizacionController {

    @Autowired
    private ReporteUtilizacionService reporteUtilizacionService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public ReporteUtilizacionDTO createReporteUtilizacion(@RequestBody ReporteUtilizacionDTO reporteUtilizacionDTO) throws IllegalOperationException, NotFoundException {
        ReporteUtilizacionEntity reporteUtilizacionEntity = modelMapper.map(reporteUtilizacionDTO, ReporteUtilizacionEntity.class);
        ReporteUtilizacionEntity createdReporteUtilizacion = reporteUtilizacionService.createReporteUtilizacion(reporteUtilizacionEntity);
        return modelMapper.map(createdReporteUtilizacion, ReporteUtilizacionDTO.class);
    }
    
    @PutMapping(value = "/{id}")
    public ReporteUtilizacionDTO updateReporteUtilizacion(@PathVariable Long id, @RequestBody ReporteUtilizacionDTO reporteUtilizacionDTO) throws IllegalOperationException, NotFoundException, EntityNotFoundException {
        ReporteUtilizacionEntity reporteUtilizacionEntity = modelMapper.map(reporteUtilizacionDTO, ReporteUtilizacionEntity.class);
        ReporteUtilizacionEntity updatedReporteUtilizacion = reporteUtilizacionService.updateReporte(id, reporteUtilizacionEntity);
        return modelMapper.map(updatedReporteUtilizacion, ReporteUtilizacionDTO.class);
    }

    @DeleteMapping(value = "/{id}")
    public void deleteReporteUtilizacion(@PathVariable Long id) throws NotFoundException, EntityNotFoundException {
        throw new UnsupportedOperationException("Eliminación de reportes no está soportada");
    }
    @GetMapping
    public List<ReporteUtilizacionDTO> findAll() {
        List<ReporteUtilizacionEntity> reportesUtilizacion = reporteUtilizacionService.getReportes();
        return modelMapper.map(reportesUtilizacion, new org.modelmapper.TypeToken<List<ReporteUtilizacionDTO>>(){}.getType());
    }
    @GetMapping(value = "/{id}")
    public ReporteUtilizacionDTO findOne(@PathVariable Long id) throws EntityNotFoundException {
        ReporteUtilizacionEntity reporteUtilizacionEntity = reporteUtilizacionService.getReporte(id);
        return modelMapper.map(reporteUtilizacionEntity, ReporteUtilizacionDTO.class);
    }
}

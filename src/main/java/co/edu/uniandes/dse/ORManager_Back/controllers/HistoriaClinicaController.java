package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.HistoriaClinicaService;

@RestController
@RequestMapping("/historiasClinicas")
public class HistoriaClinicaController {
    @Autowired
    private HistoriaClinicaService historiaClinicaService;

    /**
     * Crear una nueva historia clínica
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HistoriaClinicaEntity createHistoria(@RequestBody HistoriaClinicaEntity historiaClinica) {
        return historiaClinicaService.createHistoria(historiaClinica);
    }

    /**
     * Obtener todas las historias clínicas
     */
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<HistoriaClinicaEntity> getHistorias() {
        return historiaClinicaService.getHistorias();
    }

    /**
     * Obtener una historia clínica por ID
     */
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public HistoriaClinicaEntity getHistoria(@PathVariable Long id) throws EntityNotFoundException {
        return historiaClinicaService.getHistoriaClinica(id);
    }

    /**
     * Actualizar una historia clínica existente
     */
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public HistoriaClinicaEntity updateHistoria(
            @PathVariable Long id,
            @RequestBody HistoriaClinicaEntity historiaClinica) throws EntityNotFoundException {
        return historiaClinicaService.updateHistoria(id, historiaClinica);
    }

    /**
     * Eliminar una historia clínica por ID
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteHistoria(@PathVariable Long id) {
        historiaClinicaService.deleteHistoria(id);
    }
}

package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.HistoriaClinicaRepository;
import jakarta.persistence.EntityNotFoundException;

import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class HistoriaClinicaService {

    @Autowired
    private HistoriaClinicaRepository historiaClinicaRepository;

    // Método para crear una historia clínica
    @Transactional
    public HistoriaClinicaEntity createHistoria(HistoriaClinicaEntity historia) {
        return historiaClinicaRepository.save(historia);
    }
    public List<HistoriaClinicaEntity> getHistorias() {
        return historiaClinicaRepository.findAll();
    }
    public Optional<HistoriaClinicaEntity> getHistoria(Long id) {
        return historiaClinicaRepository.findById(id);
    }

    // Método para actualizar una historia clínica
    @Transactional
    public HistoriaClinicaEntity updateHistoria(Long id, HistoriaClinicaEntity historiaDetails) throws EntityNotFoundException{
        if (historiaClinicaRepository.existsById(id)) {
            historiaDetails.setId(id);
            return historiaClinicaRepository.save(historiaDetails);
        }
        throw new EntityNotFoundException ("Historia clínica no encontrada");
    }

    // Método para obtener una historia clínica por su ID
    @Transactional
    public HistoriaClinicaEntity getHistoriaClinica(Long historiaId) throws EntityNotFoundException {
        return historiaClinicaRepository.findById(historiaId)
            .orElseThrow(() -> new EntityNotFoundException(
                "La historia clínica con id " + historiaId + " no existe"));
    }

    // Método para eliminar una historia clínica
    @Transactional
    public void deleteHistoria(Long id) {
        historiaClinicaRepository.deleteById(id);
    }

    
}
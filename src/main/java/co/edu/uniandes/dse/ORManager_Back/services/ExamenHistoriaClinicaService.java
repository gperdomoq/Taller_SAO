package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.ExamenRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.HistoriaClinicaRepository;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;


@Slf4j
@Service
public class ExamenHistoriaClinicaService {

    @Autowired
    private ExamenRepository examenRepository;

    @Autowired
    private HistoriaClinicaRepository historiaClinicaRepository;


    String menExamen = "Examen no encontrado";

    // Obtener historia clínica asociada a un examen
    @Transactional
    public HistoriaClinicaEntity getHistoriaClinica(Long examenId) throws EntityNotFoundException {
        Optional<ExamenEntity> examen = examenRepository.findById(examenId);
        if (examen.isEmpty()) {
            throw new EntityNotFoundException(menExamen);
        }
        return examen.get().getHistoriaClinica();
    }

    // Asociar historia clínica a un examen
    @Transactional
    public ExamenEntity setHistoriaClinica(Long examenId, Long historiaId) throws EntityNotFoundException {
        Optional<ExamenEntity> examen = examenRepository.findById(examenId);
        Optional<HistoriaClinicaEntity> historia = historiaClinicaRepository.findById(historiaId);
        if (examen.isEmpty()) {
            throw new EntityNotFoundException(menExamen);
        }
        if (historia.isEmpty()) {
            throw new EntityNotFoundException("Historia clínica no encontrada");
        }
        ExamenEntity exam = examen.get();
        exam.setHistoriaClinica(historia.get());
        return examenRepository.save(exam);
    }

    public void removeHistoriaClinica(Long examenId) throws EntityNotFoundException {
        Optional<ExamenEntity> examen = examenRepository.findById(examenId);
        if (examen.isEmpty()) {
            throw new EntityNotFoundException(menExamen);
        }
        ExamenEntity exam = examen.get();
        exam.setHistoriaClinica(null);
        examenRepository.save(exam);
    }
}
package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.ExamenRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.HistoriaClinicaRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class HistoriaClinicaExamenService {

    @Autowired
    private HistoriaClinicaRepository historiaRepository;

    @Autowired
    private ExamenRepository examenRepository;


    String menExamen = "Examen no encontrado";
    String menHistoria = "Historia clínica no encontrada";


    // Método para agregar un examen a una historia clínica
    @Transactional
    public ExamenEntity addExamen(Long historiaId, Long examenId) throws EntityNotFoundException {
        Optional<HistoriaClinicaEntity> historia = historiaRepository.findById(historiaId);
        Optional<ExamenEntity> examen = examenRepository.findById(examenId);

        if (historia.isEmpty())
            throw new EntityNotFoundException(menHistoria);
        if (examen.isEmpty())
            throw new EntityNotFoundException(menExamen);

        examen.get().setHistoriaClinica(historia.get());
        historia.get().getExamenes().add(examen.get());

        return examen.get();
    }

    // Método para obtener todos los exámenes de una historia clínica
    @Transactional
    public List<ExamenEntity> getExamenes(Long historiaId) throws EntityNotFoundException {
        Optional<HistoriaClinicaEntity> historia = historiaRepository.findById(historiaId);

        if (historia.isEmpty())
            throw new EntityNotFoundException(menHistoria);

        return historia.get().getExamenes();
    }

    // Método para obtener un examen específico de una historia clínica
    @Transactional
    public ExamenEntity getExamen(Long historiaId, Long examenId) throws EntityNotFoundException {
        Optional<HistoriaClinicaEntity> historia = historiaRepository.findById(historiaId);
        Optional<ExamenEntity> examen = examenRepository.findById(examenId);

        if (historia.isEmpty())
            throw new EntityNotFoundException(menHistoria);
        if (examen.isEmpty())
            throw new EntityNotFoundException(menExamen);

        if (!historia.get().getExamenes().contains(examen.get()))
            throw new EntityNotFoundException("El examen no está asociado a la historia clínica");

        return examen.get();
    }

    // Método para reemplazar los exámenes de una historia clínica
    @Transactional
    public List<ExamenEntity> replaceExamenes(Long historiaId, List<ExamenEntity> examenes)
        throws EntityNotFoundException {

    HistoriaClinicaEntity historia = historiaRepository.findById(historiaId)
        .orElseThrow(() -> new EntityNotFoundException(
            "La historia clínica con id " + historiaId + " no existe"));

    List<ExamenEntity> nuevaLista = (examenes == null) ? new ArrayList<>() : new ArrayList<>(examenes);

    for (ExamenEntity actual : new ArrayList<>(historia.getExamenes())) {
        boolean permanece = nuevaLista.stream()
            .anyMatch(nuevo -> Objects.equals(nuevo.getId(), actual.getId()));
        if (!permanece) {
            actual.setHistoriaClinica(null);
        }
    }

    historia.getExamenes().clear();
    for (ExamenEntity nuevo : nuevaLista) {
        nuevo.setHistoriaClinica(historia);
        historia.getExamenes().add(nuevo);
    }

    return historia.getExamenes();
    }

    // Método para eliminar un examen de una historia clínica
    @Transactional
    public void removeExamen(Long historiaId, Long examenId) throws EntityNotFoundException {
        Optional<HistoriaClinicaEntity> historia = historiaRepository.findById(historiaId);
        Optional<ExamenEntity> examen = examenRepository.findById(examenId);

        if (historia.isEmpty())
            throw new EntityNotFoundException(menHistoria);
        if (examen.isEmpty())
            throw new EntityNotFoundException(menExamen);

        if (!historia.get().getExamenes().contains(examen.get()))
            throw new EntityNotFoundException("El examen no está asociado a la historia clínica");

        historia.get().getExamenes().remove(examen.get());
        examen.get().setHistoriaClinica(null);
    }
}
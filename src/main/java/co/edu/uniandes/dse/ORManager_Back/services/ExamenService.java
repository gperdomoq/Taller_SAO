package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.ExamenRepository;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class ExamenService {

    @Autowired
    private ExamenRepository examenRepository;


    // Crear examen
    public ExamenEntity createExamen(ExamenEntity examen) {
        return examenRepository.save(examen);
    }

    // Obtener examen por id
    public ExamenEntity getExamen(Long id) {
        return examenRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Examen no encontrado"));
    }

    // Listar todos los examenes
    public List<ExamenEntity> getExamenes() {
        return examenRepository.findAll();
    }

    // Actualizar examen
    public ExamenEntity updateExamen(Long id, ExamenEntity examenDetails) {
        return examenRepository.findById(id).map(examen -> {
            examen.setTipo(examenDetails.getTipo());
            examen.setFecha(examenDetails.getFecha());
            examen.setResultadoResumen(examenDetails.getResultadoResumen());
            examen.setUriArchivo(examenDetails.getUriArchivo());
            return examenRepository.save(examen);
        }).orElseThrow(() -> new RuntimeException("Examen no encontrado"));
    }

    // Eliminar examen
    public void deleteExamen(Long id) {
        examenRepository.deleteById(id);
    }
}
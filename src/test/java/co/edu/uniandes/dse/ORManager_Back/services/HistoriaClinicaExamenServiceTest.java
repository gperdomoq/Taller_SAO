package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.ExamenRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.HistoriaClinicaRepository;
import jakarta.transaction.Transactional;


@DataJpaTest
@Transactional
@Import(HistoriaClinicaExamenService.class)
class HistoriaClinicaExamenServiceTest {

    @Autowired
    private HistoriaClinicaExamenService service;

    @Autowired
    private HistoriaClinicaRepository historiaRepository;

    @Autowired
    private ExamenRepository examenRepository;

    private HistoriaClinicaEntity historia;
    private ExamenEntity examen;


    // Método para inicializar los datos de prueba
    @BeforeEach
    void setUp() {
        examenRepository.deleteAll();
        historiaRepository.deleteAll();
        historia = new HistoriaClinicaEntity();
        historia.setNota("Historia inicial");
        historiaRepository.save(historia);
        examen = new ExamenEntity();
        examen.setTipo("Examen inicial");
        examenRepository.save(examen);
    }

    // Test para agregar un examen a una historia clínica
    @Test
    void testAddExamen() throws EntityNotFoundException {
        ExamenEntity result = service.addExamen(historia.getId(), examen.getId());

        assertNotNull(result);
        assertEquals(examen.getId(), result.getId());
        assertTrue(historia.getExamenes().contains(examen));
        assertEquals(historia, examen.getHistoriaClinica());
    }

    // Test para obtener todos los exámenes de una historia clínica
    @Test
    void testGetExamenes() throws EntityNotFoundException {
        service.addExamen(historia.getId(), examen.getId());

        List<ExamenEntity> examenes = service.getExamenes(historia.getId());
        assertEquals(1, examenes.size());
        assertTrue(examenes.contains(examen));
    }

    // Test para obtener un examen específico de una historia clínica
    @Test
    void testGetExamen() throws EntityNotFoundException {
        service.addExamen(historia.getId(), examen.getId());

        ExamenEntity result = service.getExamen(historia.getId(), examen.getId());
        assertNotNull(result);
        assertEquals(examen.getId(), result.getId());
    }

    // Test para eliminar un examen de una historia clínica
    @Test
    void testRemoveExamen() throws EntityNotFoundException {
        service.addExamen(historia.getId(), examen.getId());
        service.removeExamen(historia.getId(), examen.getId());

        assertFalse(historia.getExamenes().contains(examen));
        assertNull(examen.getHistoriaClinica());
    }
}
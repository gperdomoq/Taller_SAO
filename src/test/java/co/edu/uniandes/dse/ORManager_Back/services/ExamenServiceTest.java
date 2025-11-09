package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.ExamenRepository;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(ExamenService.class)
class ExamenServiceTest {

    @Autowired
    private ExamenService examenService;

    @Autowired
    private ExamenRepository examenRepository;

    private PodamFactory factory = new PodamFactoryImpl();

    private ExamenEntity examen;


    @BeforeEach
    void setUp() {
        examenRepository.deleteAll();
        examen = factory.manufacturePojo(ExamenEntity.class);
        examen.setFecha(new Date());
        examen = examenRepository.save(examen);
    }

    
    @Test
    void testCreateExamen() {
        ExamenEntity newExamen = factory.manufacturePojo(ExamenEntity.class);
        newExamen.setFecha(new Date());

        ExamenEntity saved = examenService.createExamen(newExamen);

        assertNotNull(saved);
        assertEquals(newExamen.getTipo(), saved.getTipo());
    }

    @Test
    void testGetExamenValido() {
        ExamenEntity result = examenService.getExamen(examen.getId());
        assertNotNull(result);
        assertEquals(examen.getId(), result.getId());
    }

    @Test
    void testGetExamenInvalido() {
        assertThrows(RuntimeException.class, () -> {
            examenService.getExamen(999L);
        });
    }

    @Test
    void testGetExamenes() {
        List<ExamenEntity> examenes = examenService.getExamenes();
        assertFalse(examenes.isEmpty());
        assertTrue(examenes.stream().anyMatch(e -> e.getId().equals(examen.getId())));
    }

    @Test
    void testUpdateExamen() {
        ExamenEntity cambios = factory.manufacturePojo(ExamenEntity.class);
        cambios.setFecha(new Date());

        ExamenEntity updated = examenService.updateExamen(examen.getId(), cambios);

        assertNotNull(updated);
        assertEquals(cambios.getTipo(), updated.getTipo());
        assertEquals(cambios.getResultadoResumen(), updated.getResultadoResumen());
    }

    @Test
    void testUpdateExamenNoExistente() {
        ExamenEntity cambios = factory.manufacturePojo(ExamenEntity.class);
        cambios.setFecha(new Date());

        assertThrows(RuntimeException.class, () -> {
            examenService.updateExamen(999L, cambios);
        });
    }

    @Test
    void testDeleteExamen() {
        examenService.deleteExamen(examen.getId());
        Optional<ExamenEntity> deleted = examenRepository.findById(examen.getId());
        assertTrue(deleted.isEmpty());
    }
}
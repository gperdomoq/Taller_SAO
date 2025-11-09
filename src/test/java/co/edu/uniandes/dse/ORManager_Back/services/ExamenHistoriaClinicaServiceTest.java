package co.edu.uniandes.dse.ORManager_Back.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.ExamenRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.HistoriaClinicaRepository;
import jakarta.transaction.Transactional;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@Transactional
@Import(ExamenHistoriaClinicaService.class)
class ExamenHistoriaClinicaServiceTest {

    @Autowired
    private ExamenHistoriaClinicaService examenHistoriaClinicaService;

    @Autowired
    private ExamenRepository examenRepository;

    @Autowired
    private HistoriaClinicaRepository historiaClinicaRepository;

    // Test para asociar historia clínica a un examen
    @Test
    void testSetHistoriaClinica() throws Exception {
        HistoriaClinicaEntity historia = new HistoriaClinicaEntity();
        historia.setNota("Historia Test");
        historia = historiaClinicaRepository.save(historia);

        ExamenEntity examen = new ExamenEntity();
        examen.setTipo("Sangre");
        examen = examenRepository.save(examen);

        ExamenEntity actualizado = examenHistoriaClinicaService.setHistoriaClinica(examen.getId(), historia.getId());

        assertNotNull(actualizado.getHistoriaClinica());
        assertEquals(historia.getId(), actualizado.getHistoriaClinica().getId());
    }

    // Test para obtener historia clínica de un examen
    @Test
    void testGetHistoriaClinica() throws Exception {
        HistoriaClinicaEntity historia = new HistoriaClinicaEntity();
        historia.setNota("Historia Test");
        historia = historiaClinicaRepository.save(historia);

        ExamenEntity examen = new ExamenEntity();
        examen.setTipo("Rayos X");
        examen.setHistoriaClinica(historia);
        examen = examenRepository.save(examen);

        HistoriaClinicaEntity encontrada = examenHistoriaClinicaService.getHistoriaClinica(examen.getId());

        assertNotNull(encontrada);
        assertEquals(historia.getId(), encontrada.getId());
    }
}
package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.Date;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.HistoriaClinicaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.HistoriaClinicaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PacienteRepository;

@DataJpaTest
@Import(PacienteHistoriaClinicaService.class)
class PacienteHistoriaClinicaServiceTest {

    @Autowired
    private PacienteHistoriaClinicaService service;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private HistoriaClinicaRepository historiaRepository;

    private PacienteEntity paciente;
    private HistoriaClinicaEntity historia;

    @BeforeEach
    void setUp() {
        // Crear paciente
        paciente = new PacienteEntity();
        paciente.setNombre("Juan Pérez");
        paciente = pacienteRepository.save(paciente);

        // Crear historia clínica
        historia = new HistoriaClinicaEntity();
        historia.setCambioFecha(new Date(System.currentTimeMillis()));
        historia.setEstado("Inicial");
        historia.setNota("Nota inicial del paciente");
        historia = historiaRepository.save(historia);
    }

    @Test
    void testSetAndGetHistoria() throws EntityNotFoundException {
        // Asignar historia al paciente
        service.setHistoria(paciente.getId(), historia.getId());

        // Recuperar historia asignada
        HistoriaClinicaEntity result = service.getHistoria(paciente.getId());

        assertNotNull(result);
        assertEquals(historia.getId(), result.getId());
        assertEquals("Inicial", result.getEstado());
        assertEquals("Nota inicial del paciente", result.getNota());

        // Validar relación bidireccional
        PacienteEntity refreshedPaciente = pacienteRepository.findById(paciente.getId()).orElseThrow();
        assertEquals(result.getId(), refreshedPaciente.getHistorial().getId());
    }

    @Test
    void testReplaceHistoria() throws EntityNotFoundException {
        // Crear una nueva historia
        HistoriaClinicaEntity nueva = new HistoriaClinicaEntity();
        
        nueva.setCambioFecha(new Date(System.currentTimeMillis()));
        nueva.setEstado("Reemplazada");
        nueva.setNota("Nueva nota clínica");
        nueva = historiaRepository.save(nueva);

        service.replaceHistoria(paciente.getId(), nueva.getId());

        // Validar que ahora el paciente tenga la nueva historia
        HistoriaClinicaEntity result = service.getHistoria(paciente.getId());
        assertEquals(nueva.getId(), result.getId());
        assertEquals("Reemplazada", result.getEstado());
        assertEquals("Nueva nota clínica", result.getNota());
    }

    @Test
    void testRemoveHistoria() throws EntityNotFoundException {
        // Asignar historia y luego removerla
        service.setHistoria(paciente.getId(), historia.getId());
        service.removeHistoria(paciente.getId());

        // Debe lanzar excepción porque ya no tiene historia asociada
        assertThrows(EntityNotFoundException.class, () -> service.getHistoria(paciente.getId()));

        // Validar que el paciente efectivamente no tenga historia
        PacienteEntity refreshedPaciente = pacienteRepository.findById(paciente.getId()).orElseThrow();
        assertNull(refreshedPaciente.getHistorial());
    }

    @Test
    void testSetHistoriaPacienteNotFound() {
        assertThrows(EntityNotFoundException.class,
            () -> service.setHistoria(999L, historia.getId()));
    }

    @Test
    void testSetHistoriaHistoriaNotFound() {
        assertThrows(EntityNotFoundException.class,
            () -> service.setHistoria(paciente.getId(), 999L));
    }
}


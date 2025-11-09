package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PacienteEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.PacienteRepository;

@DataJpaTest
@Import(PacienteCirugiaService.class)
class PacienteCirugiaServiceTest {

    @Autowired
    private PacienteCirugiaService service;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private CirugiaRepository cirugiaRepository;

    private PacienteEntity paciente;
    private CirugiaEntity cirugia1;
    private CirugiaEntity cirugia2;

    @BeforeEach
    void setUp() {
        // Paciente
        paciente = new PacienteEntity();
        paciente.setNombre("María López");
        paciente.setContacto("123456789");
        paciente.setNoHistoria("HIST-001");
        paciente.setCirugias(new ArrayList<>());
        paciente = pacienteRepository.save(paciente);

        // Cirugía 1
        cirugia1 = new CirugiaEntity();
        cirugia1.setProcedimiento("Apendicectomía");
        cirugia1.setFecha(LocalDate.now());
        cirugia1.setHoraInicio(LocalTime.of(8, 0));
        cirugia1.setHoraFin(LocalTime.of(10, 0));
        cirugia1.setHoraInicioReal(LocalTime.of(8, 15));
        cirugia1.setHoraFinReal(LocalTime.of(10, 30));
        cirugia1.setDuracionEstimadaMin(120);
        cirugia1.setDuracionRealMin(135);
        cirugia1 = cirugiaRepository.save(cirugia1);

        // Cirugía 2
        cirugia2 = new CirugiaEntity();
        cirugia2.setProcedimiento("Bypass gástrico");
        cirugia2.setFecha(LocalDate.now());
        cirugia2.setHoraInicio(LocalTime.of(12, 0));
        cirugia2.setHoraFin(LocalTime.of(15, 0));
        cirugia2.setHoraInicioReal(LocalTime.of(12, 10));
        cirugia2.setHoraFinReal(LocalTime.of(15, 30));
        cirugia2.setDuracionEstimadaMin(180);
        cirugia2.setDuracionRealMin(200);
        cirugia2 = cirugiaRepository.save(cirugia2);
    }

    @Test
    void testAddCirugia() throws EntityNotFoundException {
        CirugiaEntity result = service.addCirugia(paciente.getId(), cirugia1.getId());

        assertNotNull(result);
        assertEquals(cirugia1.getId(), result.getId());
        assertEquals("Apendicectomía", result.getProcedimiento());

        // Validar relación en ambos lados
        assertTrue(paciente.getCirugias().contains(result));
        assertEquals(paciente, result.getPaciente());
    }

    @Test
    void testReplaceCirugias_Success() throws EntityNotFoundException {
    // Primero le asignamos la cirugía 1
        service.addCirugia(paciente.getId(), cirugia1.getId());

        // Ahora reemplazamos por cirugía 2 (nota: pasamos IDs)
        List<CirugiaEntity> result = service.replaceCirugias(paciente.getId(), List.of(cirugia2.getId()));

        // Verificaciones sobre el resultado retornado
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(cirugia2.getId(), result.get(0).getId());
        assertEquals("Bypass gástrico", result.get(0).getProcedimiento());

        // Validar que la lista del paciente en BD tenga solo la cirugía 2
        PacienteEntity refreshed = pacienteRepository.findById(paciente.getId()).orElseThrow();
        assertNotNull(refreshed.getCirugias());
        assertEquals(1, refreshed.getCirugias().size());
        assertEquals("Bypass gástrico", refreshed.getCirugias().get(0).getProcedimiento());
}


    @Test
    void testRemoveCirugia() throws EntityNotFoundException {
        // Le agregamos primero la cirugía 1
        service.addCirugia(paciente.getId(), cirugia1.getId());

        // Quitamos la cirugía
        service.removeCirugia(paciente.getId(), cirugia1.getId());

        // El paciente ya no debe tener esa cirugía
        PacienteEntity refreshed = pacienteRepository.findById(paciente.getId()).orElseThrow();
        assertTrue(refreshed.getCirugias().isEmpty());

        // La cirugía ya no debe estar asociada a ningún paciente
        CirugiaEntity refreshedCirugia = cirugiaRepository.findById(cirugia1.getId()).orElseThrow();
        assertNull(refreshedCirugia.getPaciente());
    }
}

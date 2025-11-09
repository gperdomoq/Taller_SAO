package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.InstrumentoEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.InstrumentoRepository;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(InstrumentoService.class)
class InstrumentoServiceTest {

    @Autowired
    private InstrumentoService instrumentoService;

    @Autowired
    private InstrumentoRepository instrumentoRepository;

    private PodamFactory factory = new PodamFactoryImpl();

    private InstrumentoEntity instrumento;

    @BeforeEach
    void setUp() {
        instrumentoRepository.deleteAll(); // limpiar tabla antes de cada test
        instrumento = factory.manufacturePojo(InstrumentoEntity.class);
        instrumento = instrumentoRepository.save(instrumento);
    }

    @Test
    void testCreateInstrumento() {
        InstrumentoEntity newInstrumento = factory.manufacturePojo(InstrumentoEntity.class);
        InstrumentoEntity saved = instrumentoService.createInstrumento(newInstrumento);

        assertNotNull(saved);
        assertEquals(newInstrumento.getNombre(), saved.getNombre());
    }

    @Test
    void testGetInstrumentos() {
        List<InstrumentoEntity> instrumentos = instrumentoService.getInstrumentos();
        assertFalse(instrumentos.isEmpty());
    }

    @Test
    void testGetInstrumentoValido() {
        Optional<InstrumentoEntity> result = instrumentoService.getInstrumento(instrumento.getId());
        assertTrue(result.isPresent());
        assertEquals(instrumento.getId(), result.get().getId());
    }

    @Test
    void testUpdateInstrumento() {
        instrumento.setReutilizable(false);
        InstrumentoEntity updated = instrumentoService.updateInstrumento(instrumento.getId(), instrumento);

        assertNotNull(updated);
        assertEquals(false, updated.getReutilizable());
    }

    @Test
    void testDeleteInstrumento() {
        instrumentoService.deleteInstrumento(instrumento.getId());
        Optional<InstrumentoEntity> deleted = instrumentoRepository.findById(instrumento.getId());
        assertTrue(deleted.isEmpty());
    }
}
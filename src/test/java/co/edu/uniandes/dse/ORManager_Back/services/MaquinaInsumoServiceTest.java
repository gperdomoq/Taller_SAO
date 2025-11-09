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

import co.edu.uniandes.dse.ORManager_Back.entities.MaquinaInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.MaquinaInsumoRepository;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(MaquinaInsumoService.class)
class MaquinaInsumoServiceTest {

    @Autowired
    private MaquinaInsumoService maquinaInsumoService;

    @Autowired
    private MaquinaInsumoRepository maquinaInsumoRepository;

    private PodamFactory factory = new PodamFactoryImpl();
    private MaquinaInsumoEntity maquina;


    @BeforeEach
    void setUp() {
        maquinaInsumoRepository.deleteAll();

        maquina = factory.manufacturePojo(MaquinaInsumoEntity.class);
        maquina = maquinaInsumoRepository.save(maquina);
    }

    
    @Test
    void testCreateMaquinaInsumo() {
        MaquinaInsumoEntity nuevaMaquina = factory.manufacturePojo(MaquinaInsumoEntity.class);
        MaquinaInsumoEntity result = maquinaInsumoService.createMaquinaInsumo(nuevaMaquina);

        assertNotNull(result);
        assertEquals(nuevaMaquina.isPortatil(), result.isPortatil());
        assertEquals(nuevaMaquina.getFechaMantenimiento(), result.getFechaMantenimiento());
    }

    @Test
    void testGetMaquinasInsumo() {
        List<MaquinaInsumoEntity> maquinas = maquinaInsumoService.getMaquinasInsumo();
        assertFalse(maquinas.isEmpty());
        assertTrue(maquinas.stream().anyMatch(m -> m.getId().equals(maquina.getId())));
    }

    @Test
    void testGetMaquinaInsumo() {
        Optional<MaquinaInsumoEntity> result = maquinaInsumoService.getMaquinaInsumo(maquina.getId());

        assertTrue(result.isPresent());
        assertEquals(maquina.getId(), result.get().getId());
    }

    @Test
    void testUpdateMaquinaInsumo() {
        MaquinaInsumoEntity nuevaMaquina = factory.manufacturePojo(MaquinaInsumoEntity.class);

        MaquinaInsumoEntity result = maquinaInsumoService.updateMaquinaInsumo(maquina.getId(), nuevaMaquina);

        assertNotNull(result);
        assertEquals(nuevaMaquina.isPortatil(), result.isPortatil());
        assertEquals(nuevaMaquina.getFechaMantenimiento(), result.getFechaMantenimiento());
    }

    @Test
    void testDeleteMaquinaInsumo() {
        maquinaInsumoService.deleteMaquinaInsumo(maquina.getId());

        Optional<MaquinaInsumoEntity> result = maquinaInsumoRepository.findById(maquina.getId());
        assertTrue(result.isEmpty());
    }
}
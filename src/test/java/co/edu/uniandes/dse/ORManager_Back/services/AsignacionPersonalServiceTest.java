package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionPersonalEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Import(AsignacionPersonalService.class)
public class AsignacionPersonalServiceTest {

    @Autowired
    private AsignacionPersonalService asignacionPersonalService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private AsignacionPersonalEntity asignacionPersonal;

    @BeforeEach
    void setUp() {
        asignacionPersonal = factory.manufacturePojo(AsignacionPersonalEntity.class);
        entityManager.persist(asignacionPersonal);
    }

    @Test
    void testCreateAsignacionPersonal() throws IllegalOperationException {
        AsignacionPersonalEntity newAsignacion = factory.manufacturePojo(AsignacionPersonalEntity.class);
        AsignacionPersonalEntity result = asignacionPersonalService.createAsignacionPersonal(newAsignacion);

        assertNotNull(result);
        assertEquals(newAsignacion.getRol(), result.getRol());
    }

    @Test
    void testGetAsignacionesPersonal() {
        List<AsignacionPersonalEntity> asignaciones = asignacionPersonalService.getAsignacionesPersonal();
        assertNotNull(asignaciones);
        assertEquals(1, asignaciones.size());
    }

    @Test
    void testGetAsignacionPersonalById() throws EntityNotFoundException {
        AsignacionPersonalEntity result = asignacionPersonalService.getAsignacionPersonal(asignacionPersonal.getId());
        assertNotNull(result);
        assertEquals(asignacionPersonal.getRol(), result.getRol());
    }

    @Test
    void testGetAsignacionPersonalByInvalidId() {
        assertThrows(EntityNotFoundException.class, () -> {
            asignacionPersonalService.getAsignacionPersonal(999L);
        });
    }

    
//    @Test
//    void testUpdateAsignacionPersonal() throws EntityNotFoundException, IllegalOperationException {
//        AsignacionPersonalEntity updatedAsignacion = factory.manufacturePojo(AsignacionPersonalEntity.class);
//        updatedAsignacion.setRol(AsignacionPersonalEntity.RolSistema.ADMINISTRADOR);
//        AsignacionPersonalEntity result = asignacionPersonalService.updateAsignacionPersonal(asignacionPersonal.getId(), updatedAsignacion);
//        assertNotNull(result);
//        assertEquals(AsignacionPersonalEntity.RolSistema.ADMINISTRADOR, result.getRol());
//    }

    @Test
    void testDeleteAsignacionPersonal() throws EntityNotFoundException {
        asignacionPersonalService.deleteAsignacionPersonal(asignacionPersonal.getId());
        assertThrows(EntityNotFoundException.class, () -> {
            asignacionPersonalService.getAsignacionPersonal(asignacionPersonal.getId());
        });
    }
}

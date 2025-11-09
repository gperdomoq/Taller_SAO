package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EstadoCirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Transactional
@Import(RegistroEstadoService.class)
class RegistroEstadoServiceTest {

    @Autowired
    private RegistroEstadoService registroEstadoService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private List<RegistroEstadoEntity> registros = new ArrayList<>();
    private CirugiaEntity cirugia;
    private EnfermeraEntity enfermera;

    @BeforeEach
    void setUp() {
        clearData();
        insertData();
    }

    private void clearData() {
        entityManager.getEntityManager().createQuery("delete from RegistroEstadoEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from CirugiaEntity").executeUpdate();
        entityManager.getEntityManager().createQuery("delete from EnfermeraEntity").executeUpdate();
    }

    private void insertData() {
        cirugia = factory.manufacturePojo(CirugiaEntity.class);
        //cirugia.setTipo("Ortopedia");
        //cirugia.setFechaHora(LocalDateTime.now().plusDays(1));
        //cirugia.setEstado(EstadoCirugiaEntity.PROGRAMADA.name());
        entityManager.persist(cirugia);

        enfermera = factory.manufacturePojo(EnfermeraEntity.class);
        enfermera.setNombre("Nurse 1");
        enfermera.setContacto("nurse@mail.com");
        entityManager.persist(enfermera);

        for (int i = 0; i < 3; i++) {
            RegistroEstadoEntity r = factory.manufacturePojo(RegistroEstadoEntity.class);
            r.setFecha(LocalDate.now().minusDays(i));
            r.setNuevoEstado(EstadoCirugiaEntity.PROGRAMADA);
            r.setObservaciones("Obs " + i);
            // si tu entidad lo exige:
            r.setCirugia(cirugia);
            r.setActualizadaPor(enfermera);

            entityManager.persist(r);
            registros.add(r);
        }
    }

    @Test
    void testCreateRegistro() throws IllegalOperationException {
        RegistroEstadoEntity nuevo = factory.manufacturePojo(RegistroEstadoEntity.class);
        nuevo.setFecha(LocalDate.now());
        nuevo.setNuevoEstado(EstadoCirugiaEntity.EN_PROGRESO);
        nuevo.setObservaciones("Inicia cirugía");
        nuevo.setCirugia(cirugia);
        nuevo.setActualizadaPor(enfermera);

        RegistroEstadoEntity result = registroEstadoService.createRegistro(nuevo);

        assertNotNull(result);
        RegistroEstadoEntity stored = entityManager.find(RegistroEstadoEntity.class, result.getId());
        assertEquals(EstadoCirugiaEntity.EN_PROGRESO, stored.getNuevoEstado());
        assertEquals("Inicia cirugía", stored.getObservaciones());
    }

    @Test
    void testCreateRegistroInvalidFecha() {
        assertThrows(IllegalOperationException.class, () -> {
            RegistroEstadoEntity nuevo = new RegistroEstadoEntity();
            nuevo.setNuevoEstado(EstadoCirugiaEntity.CANCELADA);
            nuevo.setCirugia(cirugia);
            nuevo.setActualizadaPor(enfermera);
            registroEstadoService.createRegistro(nuevo);
        });
    }

    @Test
    void testGetRegistros() {
        List<RegistroEstadoEntity> list = registroEstadoService.getRegistros();
        assertEquals(registros.size(), list.size());
    }

    @Test
    void testGetRegistro() throws EntityNotFoundException {
        RegistroEstadoEntity e = registros.get(0);
        RegistroEstadoEntity result = registroEstadoService.getRegistro(e.getId());
        assertNotNull(result);
        assertEquals(e.getId(), result.getId());
        assertEquals(e.getNuevoEstado(), result.getNuevoEstado());
    }

    @Test
    void testGetRegistroInexistente() {
        assertThrows(EntityNotFoundException.class, () -> registroEstadoService.getRegistro(0L));
    }

    @Test
    void testUpdateRegistro() throws EntityNotFoundException, IllegalOperationException {
        RegistroEstadoEntity base = registros.get(0);
        RegistroEstadoEntity pojo = new RegistroEstadoEntity();
        pojo.setFecha(LocalDate.now());
        pojo.setNuevoEstado(EstadoCirugiaEntity.FINALIZADA);
        pojo.setObservaciones("Se finaliza sin novedades");
        // si tu entidad exige mantener referencias, puedes copiarlas del base (no obligatorio para el CRUD)
        pojo.setCirugia(base.getCirugia());
        pojo.setActualizadaPor(base.getActualizadaPor());

        RegistroEstadoEntity updated = registroEstadoService.updateRegistro(base.getId(), pojo);

        RegistroEstadoEntity stored = entityManager.find(RegistroEstadoEntity.class, base.getId());
        assertEquals(EstadoCirugiaEntity.FINALIZADA, stored.getNuevoEstado());
        assertEquals("Se finaliza sin novedades", stored.getObservaciones());
    }

    @Test
    void testUpdateRegistroInexistente() {
        assertThrows(EntityNotFoundException.class, () -> {
            RegistroEstadoEntity pojo = new RegistroEstadoEntity();
            pojo.setFecha(LocalDate.now());
            pojo.setNuevoEstado(EstadoCirugiaEntity.CANCELADA);
            registroEstadoService.updateRegistro(0L, pojo);
        });
    }

    @Test
    void testDeleteRegistro() throws EntityNotFoundException {
        RegistroEstadoEntity e = registros.get(0);
        registroEstadoService.deleteRegistro(e.getId());
        RegistroEstadoEntity deleted = entityManager.find(RegistroEstadoEntity.class, e.getId());
        assertNull(deleted);
    }

    @Test
    void testDeleteRegistroInexistente() {
        assertThrows(EntityNotFoundException.class, () -> registroEstadoService.deleteRegistro(0L));
    }
}
package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;

@DataJpaTest
@Transactional
@Import(RegistroEstadoEnfermeraService.class)
class RegistroEstadoEnfermeraServiceTest {

    @Autowired private RegistroEstadoEnfermeraService service;
    @Autowired private TestEntityManager em;

    private EnfermeraEntity enfA, enfB;
    private CirugiaEntity cirugia;
    private RegistroEstadoEntity registro;

    @BeforeEach
    void setUp() {
        enfA = new EnfermeraEntity();
        enfA.setNombre("Enf A");
        enfA.setContacto("a@demo.com");
        em.persist(enfA);

        enfB = new EnfermeraEntity();
        enfB.setNombre("Enf B");
        enfB.setContacto("b@demo.com");
        em.persist(enfB);

        cirugia = new CirugiaEntity();
        cirugia.setProcedimiento("Colecistectomía");
        cirugia.setFecha(LocalDate.now());
        em.persist(cirugia);

        registro = new RegistroEstadoEntity();
        registro.setFecha(LocalDate.now());
        registro.setCirugia(cirugia);
        registro.setActualizadaPor(enfA); // requerido por optional=false
        em.persist(registro);

        em.flush();
        em.clear();
    }

    @Test
    void testGetEnfermeraByRegistro_ok() throws Exception {
        EnfermeraEntity got = service.getEnfermeraByRegistro(registro.getId());
        assertEquals(enfA.getId(), got.getId());
    }

    @Test
    void testReplaceEnfermera_ok() throws Exception {
        EnfermeraEntity nueva = service.replaceEnfermera(registro.getId(), enfB.getId());
        assertEquals(enfB.getId(), nueva.getId());
        RegistroEstadoEntity rec = em.find(RegistroEstadoEntity.class, registro.getId());
        assertEquals(enfB.getId(), rec.getActualizadaPor().getId());
    }

    @Test
    void testAddEnfermeraToRegistro_ok() throws Exception {
        EnfermeraEntity e = service.addEnfermeraToRegistro(registro.getId(), enfB.getId());
        assertEquals(enfB.getId(), e.getId());
        RegistroEstadoEntity rec = em.find(RegistroEstadoEntity.class, registro.getId());
        assertEquals(enfB.getId(), rec.getActualizadaPor().getId());
    }

    @Test
    void testInvalidIds() {
        assertThrows(EntityNotFoundException.class, () -> service.getEnfermeraByRegistro(0L));
        assertThrows(EntityNotFoundException.class, () -> service.replaceEnfermera(0L, enfB.getId()));
        assertThrows(EntityNotFoundException.class, () -> service.replaceEnfermera(registro.getId(), 0L));
    }
}

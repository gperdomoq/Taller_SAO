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

import java.util.List;

@DataJpaTest
@Transactional
@Import(CirugiaRegistroEstadoService.class)
class CirugiaRegistroEstadoServiceTest {

    @Autowired private CirugiaRegistroEstadoService service;
    @Autowired private TestEntityManager em;

    private CirugiaEntity cirugia;
    private RegistroEstadoEntity reg1, reg2;
    private EnfermeraEntity enf;

    @BeforeEach
    void setUp() {
        cirugia = new CirugiaEntity();
        cirugia.setProcedimiento("Apendicectomía");
        cirugia.setFecha(LocalDate.now());
        em.persist(cirugia);

        //Aquí realicé el cambio
        CirugiaEntity cirugiaTmp = new CirugiaEntity();
        cirugiaTmp.setProcedimiento("Temporal");
        cirugiaTmp.setFecha(LocalDate.now());
        em.persist(cirugiaTmp);

        enf = new EnfermeraEntity();
        enf.setNombre("Enfermera");
        enf.setContacto("enf@demo.com");
        em.persist(enf);

        reg1 = new RegistroEstadoEntity();
        reg1.setFecha(LocalDate.now().minusDays(1));
        reg1.setCirugia(cirugia);       
        reg1.setActualizadaPor(enf);    
        em.persist(reg1);

        reg2 = new RegistroEstadoEntity();
        reg2.setFecha(LocalDate.now());
        reg2.setCirugia(cirugiaTmp);    
        reg2.setActualizadaPor(enf);    
        em.persist(reg2);

        em.flush();
        em.clear();
    }

    @Test
    void testAddRegistroToCirugia_ok() throws Exception {
        RegistroEstadoEntity r = service.addRegistroToCirugia(cirugia.getId(), reg2.getId());
        assertNotNull(r);
        RegistroEstadoEntity rec = em.find(RegistroEstadoEntity.class, reg2.getId());
        assertEquals(cirugia.getId(), rec.getCirugia().getId());
    }

    @Test
    void testGetRegistrosByCirugia_ok() throws Exception {
        // Asociar reg2 primero
        service.addRegistroToCirugia(cirugia.getId(), reg2.getId());
        List<RegistroEstadoEntity> list = service.getRegistrosByCirugia(cirugia.getId());
        assertEquals(2, list.size());
        assertTrue(list.stream().allMatch(it -> it.getCirugia().getId().equals(cirugia.getId())));
    }

    @Test
    void testInvalidIds() {
        assertThrows(EntityNotFoundException.class, () -> service.addRegistroToCirugia(0L, reg2.getId()));
        assertThrows(EntityNotFoundException.class, () -> service.addRegistroToCirugia(cirugia.getId(), 0L));
        assertThrows(EntityNotFoundException.class, () -> service.getRegistrosByCirugia(0L));
    }
}


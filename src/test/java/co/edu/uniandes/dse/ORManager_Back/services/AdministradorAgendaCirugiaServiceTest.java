package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.AdministradorEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.AgendaCirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;

@DataJpaTest
@Transactional
@Import(AdministradorAgendaCirugiaService.class)
class AdministradorAgendaCirugiaServiceTest {

    @Autowired private AdministradorAgendaCirugiaService service;
    @Autowired private TestEntityManager em;

    private AdministradorEntity admin;
    private AgendaCirugiaEntity agenda1;
    private AgendaCirugiaEntity agenda2;

    @BeforeEach
    void setUp() {
        admin = new AdministradorEntity();
        admin.setNombre("Admin Uno");
        admin.setContacto("admin@demo.com");
        em.persist(admin);

        agenda1 = new AgendaCirugiaEntity();
        agenda1.setNombre("Agenda Principal");
        em.persist(agenda1);

        agenda2 = new AgendaCirugiaEntity();
        agenda2.setNombre("Agenda Alterna");
        em.persist(agenda2);

        em.flush();
        em.clear();
    }

    @Test
    void testAddAgendaToAdministrador_ok() throws Exception {
        AgendaCirugiaEntity result = service.addAgendaToAdministrador(admin.getId(), agenda1.getId());
        assertNotNull(result);
        AdministradorEntity rec = em.find(AdministradorEntity.class, admin.getId());
        assertEquals(agenda1.getId(), rec.getAgenda().getId());
        assertEquals(admin.getId(), em.find(AgendaCirugiaEntity.class, agenda1.getId()).getAdministrador().getId());
    }

    @Test
    void testGetAgendaByAdministrador_ok() throws Exception {
        // Asocia primero
        service.addAgendaToAdministrador(admin.getId(), agenda1.getId());
        AgendaCirugiaEntity got = service.getAgendaByAdministrador(admin.getId());
        assertEquals(agenda1.getId(), got.getId());
    }

    @Test
    void testReplaceAgenda_ok() throws Exception {
        service.addAgendaToAdministrador(admin.getId(), agenda1.getId());
        AgendaCirugiaEntity nueva = service.replaceAgenda(admin.getId(), agenda2.getId());
        assertEquals(agenda2.getId(), nueva.getId());
        AdministradorEntity rec = em.find(AdministradorEntity.class, admin.getId());
        assertEquals(agenda2.getId(), rec.getAgenda().getId());
        assertNull(em.find(AgendaCirugiaEntity.class, agenda1.getId()).getAdministrador());
    }

    @Test
    void testRemoveAgendaFromAdministrador_ok() throws Exception {
        service.addAgendaToAdministrador(admin.getId(), agenda1.getId());
        service.removeAgendaFromAdministrador(admin.getId());
        AdministradorEntity rec = em.find(AdministradorEntity.class, admin.getId());
        assertNull(rec.getAgenda());
    }

    @Test
    void testAddAgenda_invalidIds() {
        assertThrows(EntityNotFoundException.class, () -> service.addAgendaToAdministrador(0L, agenda1.getId()));
        assertThrows(EntityNotFoundException.class, () -> service.addAgendaToAdministrador(admin.getId(), 0L));
    }

    @Test
    void testAddAgenda_adminYaTieneAgenda() throws Exception {
        service.addAgendaToAdministrador(admin.getId(), agenda1.getId());
        assertThrows(IllegalOperationException.class,
            () -> service.addAgendaToAdministrador(admin.getId(), agenda2.getId()));
    }
}

package co.edu.uniandes.dse.ORManager_Back.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import co.edu.uniandes.dse.ORManager_Back.entities.AdministradorEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.PersonaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.UsuarioSistemaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import uk.co.jemos.podam.api.PodamFactory;
import uk.co.jemos.podam.api.PodamFactoryImpl;

@DataJpaTest
@Import(PersonaUsuarioSistemaService.class)
public class PersonaUsuarioSistemaServiceTest {

    @Autowired
    private PersonaUsuarioSistemaService personaUsuarioSistemaService;

    @Autowired
    private TestEntityManager entityManager;

    private PodamFactory factory = new PodamFactoryImpl();

    private PersonaEntity persona;
    private UsuarioSistemaEntity usuarioSistema;

    @BeforeEach
    void setUp() {

        entityManager.flush();
        entityManager.clear();
        persona = factory.manufacturePojo(AdministradorEntity.class);

        if (persona.getNombre() == null || persona.getNombre().isBlank()) {
            persona.setNombre("Nombre Test");
        }
        if (persona.getContacto() == null || persona.getContacto().isBlank()) {
            persona.setContacto("Contacto Test");
        }
        entityManager.persist(persona);

        usuarioSistema = factory.manufacturePojo(UsuarioSistemaEntity.class);

        if (usuarioSistema.getUsername() == null || usuarioSistema.getUsername().isBlank()) {
            usuarioSistema.setUsername("UsuarioTest");
        }
        if (usuarioSistema.getHashPassword() == null || usuarioSistema.getHashPassword().isBlank()) {
            usuarioSistema.setHashPassword("PasswordTest");
        }
        if (usuarioSistema.getRol() == null) {
            usuarioSistema.setRol(UsuarioSistemaEntity.RolSistema.ADMINISTRADOR);
        }
        usuarioSistema.setActivo(true);

        usuarioSistema.setPersona(persona);
        entityManager.persist(usuarioSistema);

        persona.getUsuariosSistema().add(usuarioSistema);
        entityManager.merge(persona);
    }

    //@Test
    //void testGetUsuariosSistemaByPersona() throws EntityNotFoundException {
    //    List<UsuarioSistemaEntity> result = personaUsuarioSistemaService.getUsuariosSistemaByPersona(persona.getId());
    //    assertNotNull(result);
    //    assertEquals(1, result.size());
    //    assertEquals(usuarioSistema.getId(), result.get(0).getId());
    //}

    @Test
    void testAddUsuarioSistemaToPersona() throws EntityNotFoundException {
        UsuarioSistemaEntity newUsuarioSistema = factory.manufacturePojo(UsuarioSistemaEntity.class);
        entityManager.persist(newUsuarioSistema);

        UsuarioSistemaEntity result = personaUsuarioSistemaService.addUsuarioSistemaToPersona(persona.getId(),
                newUsuarioSistema.getId());
        assertNotNull(result);
        assertEquals(persona.getId(), result.getPersona().getId());
    }

    @Test
    void testGetUsuariosSistemaByInvalidPersona() {
        assertThrows(EntityNotFoundException.class, () -> {
            personaUsuarioSistemaService.getUsuariosSistemaByPersona(999L);
        });
    }

    @Test
    void testAddUsuarioSistemaToInvalidPersona() {
        assertThrows(EntityNotFoundException.class, () -> {
            personaUsuarioSistemaService.addUsuarioSistemaToPersona(999L, usuarioSistema.getId());
        });
    }
}

package co.edu.uniandes.dse.ORManager_Back.services;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.AdministradorEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.AdministradorRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AdministradorService {

    @Autowired
    private AdministradorRepository administradorRepository;

    /**
     * Crear un nuevo Administrador
     */
    @Transactional
    public AdministradorEntity createAdministrador(AdministradorEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de un administrador");
        // Administrador hereda de Persona: validar nombre y contacto
        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre no puede estar vacío");
        if (entity.getContacto() == null || entity.getContacto().isEmpty())
            throw new IllegalOperationException("El contacto no puede estar vacío");

        log.info("Termina proceso de creación de un administrador");
        return administradorRepository.save(entity);
    }

    /**
     * Obtener todos los administradores
     */
    @Transactional
    public List<AdministradorEntity> getAdministradores() {
        log.info("Inicia proceso de consultar todos los administradores");
        return administradorRepository.findAll();
    }

    /**
     * Buscar un administrador por ID
     */
    @Transactional
    public AdministradorEntity getAdministrador(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el administrador con id = {0}", id);
        Optional<AdministradorEntity> administrador = administradorRepository.findById(id);
        if (administrador.isEmpty())
            throw new EntityNotFoundException("Administrador no encontrado");
        return administrador.get();
    }

    /**
     * Actualizar un administrador
     */
    @Transactional
    public AdministradorEntity updateAdministrador(Long id, AdministradorEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el administrador con id = {0}", id);
        Optional<AdministradorEntity> administrador = administradorRepository.findById(id);
        if (administrador.isEmpty())
            throw new EntityNotFoundException("Administrador no encontrado");

        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre no puede estar vacío");
        if (entity.getContacto() == null || entity.getContacto().isEmpty())
            throw new IllegalOperationException("El contacto no puede estar vacío");

        entity.setId(id);
        log.info("Termina proceso de actualizar el administrador con id = {0}", id);
        return administradorRepository.save(entity);
    }

    /**
     * Eliminar un administrador
     */
    @Transactional
    public void deleteAdministrador(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar el administrador con id = {0}", id);
        Optional<AdministradorEntity> administrador = administradorRepository.findById(id);
        if (administrador.isEmpty())
            throw new EntityNotFoundException("Administrador no encontrado");

        administradorRepository.deleteById(id);
        log.info("Termina proceso de borrar el administrador con id = {0}", id);
    }
}
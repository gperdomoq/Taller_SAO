package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import co.edu.uniandes.dse.ORManager_Back.entities.UsuarioSistemaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.UsuarioSistemaRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class UsuarioSistemaService {

    @Autowired
    private UsuarioSistemaRepository usuarioSistemaRepository;

    /**
     * Crear un nuevo usuario del sistema
     */
    @Transactional
    public UsuarioSistemaEntity createUsuarioSistema(UsuarioSistemaEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de usuario del sistema");
        if (entity == null)
            throw new IllegalOperationException("El usuario no puede ser null");
        if (entity.getUsername() == null || entity.getUsername().isBlank())
            throw new IllegalOperationException("El username del usuario no puede ser null o vacío");
        return usuarioSistemaRepository.save(entity);
    }

    /**
     * Obtener todos los usuarios del sistema
     */
    @Transactional
    public List<UsuarioSistemaEntity> getUsuariosSistema() {
        log.info("Inicia proceso de consultar todos los usuarios del sistema");
        return usuarioSistemaRepository.findAll();
    }

    /**
     * Buscar un usuario del sistema por id
     */
    @Transactional
    public UsuarioSistemaEntity getUsuarioSistema(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar usuario del sistema con id = {}", id);
        return usuarioSistemaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El usuario del sistema no existe"));
    }

    /**
     * Actualizar un usuario del sistema
     */
    @Transactional
    public UsuarioSistemaEntity updateUsuarioSistema(Long id, UsuarioSistemaEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar usuario del sistema con id = {}", id);
        usuarioSistemaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("El usuario del sistema no existe"));
        entity.setId(id);
        return usuarioSistemaRepository.save(entity);
    }

    /**
     * Eliminar un usuario del sistema por id
     */
    @Transactional
    public void deleteUsuarioSistema(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar usuario del sistema con id = {}", id);
        if (!usuarioSistemaRepository.existsById(id))
            throw new EntityNotFoundException("El usuario del sistema no existe");

        usuarioSistemaRepository.deleteById(id);
    }
}

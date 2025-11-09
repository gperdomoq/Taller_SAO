package co.edu.uniandes.dse.ORManager_Back.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.EquipoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.EquipoRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class EquipoService {

    @Autowired
    private EquipoRepository equipoRepository;

    private static final String NO_EQUIPO = "Equipo no encontrado";

    @Transactional
    public EquipoEntity createEquipo(EquipoEntity entity) throws IllegalOperationException {
        log.info("Inicia proceso de creación de un equipo");
        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre del equipo no puede estar vacío");

        String codigo = generarCodigoInventario();
        entity.setCodigoInventario(codigo);

        log.info("Termina proceso de creación del equipo");
        return equipoRepository.save(entity);
    }

    @Transactional
    public List<EquipoEntity> getEquipos() {
        log.info("Inicia proceso de consultar todos los equipos");
        return equipoRepository.findAll();
    }

    @Transactional
    public EquipoEntity getEquipo(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de consultar el equipo con id = {}", id);
        return equipoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException(NO_EQUIPO));
    }

    @Transactional
    public List<EquipoEntity> getEquiposPorNombre(String nombre){
        log.info("Inicia proceso de consultar el equipo con nombre = {}", nombre);
        return equipoRepository.findByNombre(nombre);
    }

    @Transactional
    public List<EquipoEntity> buscarEquipos(String filtro) {
        return equipoRepository.findByNombreContainingIgnoreCaseOrTipoContainingIgnoreCase(filtro, filtro);
    }


    @Transactional
    public String generarCodigoInventario() {
        long count = equipoRepository.count() + 1;
        return String.format("EQ-%04d", count);
    }

    @Transactional
    public EquipoEntity updateEquipo(Long id, EquipoEntity entity)
            throws EntityNotFoundException, IllegalOperationException {
        log.info("Inicia proceso de actualizar el equipo con id = {}", id);
        Optional<EquipoEntity> equipoEntity = equipoRepository.findById(id);
        if (equipoEntity.isEmpty())
            throw new EntityNotFoundException(NO_EQUIPO);

        if (entity.getNombre() == null || entity.getNombre().isEmpty())
            throw new IllegalOperationException("El nombre del equipo no puede estar vacío");
        entity.setCodigoInventario(equipoEntity.get().getCodigoInventario());
        entity.setId(id);
        return equipoRepository.save(entity);
    }

    @Transactional
    public void deleteEquipo(Long id) throws EntityNotFoundException {
        log.info("Inicia proceso de borrar el equipo con id = {}", id);
        if (!equipoRepository.existsById(id))
            throw new EntityNotFoundException(NO_EQUIPO);

        equipoRepository.deleteById(id);
    }

}

package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.repositories.RegistroEstadoRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.EnfermeraRepository;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class RegistroEstadoEnfermeraService {

    @Autowired private RegistroEstadoRepository registroRepository;
    @Autowired private EnfermeraRepository enfermeraRepository;

    /** Asocia una enfermera a un registro (1:1) */
    @Transactional
    public EnfermeraEntity addEnfermeraToRegistro(Long registroId, Long enfermeraId)
            throws EntityNotFoundException {

        RegistroEstadoEntity registro = registroRepository.findById(registroId)
                .orElseThrow(() -> new EntityNotFoundException("Registro de estado no encontrado"));

        EnfermeraEntity enfermera = enfermeraRepository.findById(enfermeraId)
                .orElseThrow(() -> new EntityNotFoundException("Enfermera no encontrada"));

        // Mantener ambos lados si mapeaste bidireccional
        registro.setActualizadaPor(enfermera);
        // enfermera.setRegistroEstado(registro); // solo si tu mapeo 1:1 lo tiene

        return enfermeraRepository.save(enfermera);
    }

    /** Obtiene la enfermera asociada a un registro */
    @Transactional
    public EnfermeraEntity getEnfermeraByRegistro(Long registroId) throws EntityNotFoundException {
        RegistroEstadoEntity registro = registroRepository.findById(registroId)
                .orElseThrow(() -> new EntityNotFoundException("Registro de estado no encontrado"));
        if (registro.getActualizadaPor() == null)
            throw new EntityNotFoundException("El registro no tiene enfermera asociada");
        return registro.getActualizadaPor();
    }

    /** Reemplaza la enfermera asociada a un registro */
    @Transactional
    public EnfermeraEntity replaceEnfermera(Long registroId, Long nuevaEnfermeraId)
            throws EntityNotFoundException {

        RegistroEstadoEntity registro = registroRepository.findById(registroId)
                .orElseThrow(() -> new EntityNotFoundException("Registro de estado no encontrado"));

        EnfermeraEntity nueva = enfermeraRepository.findById(nuevaEnfermeraId)
                .orElseThrow(() -> new EntityNotFoundException("Enfermera no encontrada"));

        registro.setActualizadaPor(nueva);
        return enfermeraRepository.save(nueva);
    }

    /** Desasocia la enfermera del registro (si tu mapeo lo permite) */
    @Transactional
    public void removeEnfermeraFromRegistro(Long registroId) throws EntityNotFoundException {
        RegistroEstadoEntity registro = registroRepository.findById(registroId)
                .orElseThrow(() -> new EntityNotFoundException("Registro de estado no encontrado"));
        if (registro.getActualizadaPor() == null)
            throw new EntityNotFoundException("El registro no tiene enfermera asociada");
        registro.setActualizadaPor(null);
        registroRepository.save(registro);
    }
}

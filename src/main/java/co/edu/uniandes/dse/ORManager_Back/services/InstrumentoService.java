package co.edu.uniandes.dse.ORManager_Back.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.uniandes.dse.ORManager_Back.entities.InstrumentoEntity;
import co.edu.uniandes.dse.ORManager_Back.repositories.InstrumentoRepository;

import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
public class InstrumentoService {

    @Autowired
    private InstrumentoRepository instrumentoRepository;


    // Crear instrumento
    @Transactional
    public InstrumentoEntity createInstrumento(InstrumentoEntity instrumento) {
        return instrumentoRepository.save(instrumento);
    }

    // Obtener todos los instrumentos
    public List<InstrumentoEntity> getInstrumentos() {
        return instrumentoRepository.findAll();
    }

    // Obtener instrumento por id
    public Optional<InstrumentoEntity> getInstrumento(Long id) {
        return instrumentoRepository.findById(id);
    }

    // Actualizar instrumento
    @Transactional
    public InstrumentoEntity updateInstrumento(Long id, InstrumentoEntity instrumento) {
        instrumento.setId(id);
        return instrumentoRepository.save(instrumento);
    }

    // Eliminar instrumento
    @Transactional
    public void deleteInstrumento(Long id) {
        instrumentoRepository.deleteById(id);
    }
}
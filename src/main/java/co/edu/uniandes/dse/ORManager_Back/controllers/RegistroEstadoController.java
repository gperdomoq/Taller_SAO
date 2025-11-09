package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.RegistroEstadoDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.RegistroEstadoDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.entities.RegistroEstadoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.repositories.CirugiaRepository;
import co.edu.uniandes.dse.ORManager_Back.repositories.EnfermeraRepository;
import co.edu.uniandes.dse.ORManager_Back.services.RegistroEstadoService;

@RestController
@RequestMapping(value = "/registros-estado")
public class RegistroEstadoController {

    @Autowired private RegistroEstadoService service;
    @Autowired private EnfermeraRepository enfermeraRepository;
    @Autowired private CirugiaRepository cirugiaRepository;
    @Autowired private ModelMapper modelMapper;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<RegistroEstadoDetailDTO> findAll() {
        List<RegistroEstadoEntity> list = service.getRegistros();
        return modelMapper.map(list, new TypeToken<List<RegistroEstadoDetailDTO>>(){}.getType());
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public RegistroEstadoDetailDTO findOne(@PathVariable Long id) throws EntityNotFoundException {
        RegistroEstadoEntity e = service.getRegistro(id);
        return modelMapper.map(e, RegistroEstadoDetailDTO.class);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegistroEstadoDTO create(@RequestBody RegistroEstadoDTO dto)
            throws IllegalOperationException, EntityNotFoundException {

        if (dto.getEnfermeraId() == null)
            throw new IllegalOperationException("enfermeraId es obligatorio");
        if (dto.getCirugiaId() == null)
            throw new IllegalOperationException("cirugiaId es obligatorio");

        RegistroEstadoEntity entity = modelMapper.map(dto, RegistroEstadoEntity.class);

        EnfermeraEntity enf = enfermeraRepository.findById(dto.getEnfermeraId())
                .orElseThrow(() -> new EntityNotFoundException("Enfermera no encontrada"));
        entity.setActualizadaPor(enf);

        CirugiaEntity cir = cirugiaRepository.findById(dto.getCirugiaId())
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));
        entity.setCirugia(cir);

        RegistroEstadoEntity saved = service.createRegistro(entity);
        RegistroEstadoDTO out = modelMapper.map(saved, RegistroEstadoDTO.class);
        out.setEnfermeraId(saved.getActualizadaPor() != null ? saved.getActualizadaPor().getId() : null);
        out.setCirugiaId(saved.getCirugia() != null ? saved.getCirugia().getId() : null);
        return out;
    }

    @PutMapping(value = "/{id}")
    @ResponseStatus(HttpStatus.OK)
    public RegistroEstadoDTO update(@PathVariable Long id, @RequestBody RegistroEstadoDTO dto)
            throws EntityNotFoundException, IllegalOperationException {

        if (dto.getEnfermeraId() == null)
            throw new IllegalOperationException("enfermeraId es obligatorio");
        if (dto.getCirugiaId() == null)
            throw new IllegalOperationException("cirugiaId es obligatorio");

        RegistroEstadoEntity upd = modelMapper.map(dto, RegistroEstadoEntity.class);

        EnfermeraEntity enf = enfermeraRepository.findById(dto.getEnfermeraId())
                .orElseThrow(() -> new EntityNotFoundException("Enfermera no encontrada"));
        upd.setActualizadaPor(enf);

        CirugiaEntity cir = cirugiaRepository.findById(dto.getCirugiaId())
                .orElseThrow(() -> new EntityNotFoundException("Cirugía no encontrada"));
        upd.setCirugia(cir);

        RegistroEstadoEntity result = service.updateRegistro(id, upd);

        RegistroEstadoDTO out = modelMapper.map(result, RegistroEstadoDTO.class);
        out.setEnfermeraId(result.getActualizadaPor() != null ? result.getActualizadaPor().getId() : null);
        out.setCirugiaId(result.getCirugia() != null ? result.getCirugia().getId() : null);
        return out;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) throws EntityNotFoundException {
        service.deleteRegistro(id);
    }
}

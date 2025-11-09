package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.ORManager_Back.dto.ExamenDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.ExamenDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.ExamenEntity;
import co.edu.uniandes.dse.ORManager_Back.services.ExamenService;


@RestController
@RequestMapping("/examenes")
public class ExamenController {

    @Autowired
    private ExamenService examenService;

    @Autowired
    private ModelMapper modelMapper;


    // Busca y lista todos los examenes
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ExamenDetailDTO> list() {
        return examenService.getExamenes().stream().map(e -> modelMapper.map(e, ExamenDetailDTO.class))
            .toList();
    }

    // Busca un examen por id
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ExamenDetailDTO get(@PathVariable Long id) {
        ExamenEntity entity = examenService.getExamen(id);
        return modelMapper.map(entity, ExamenDetailDTO.class);
    }

    // Crea un nuevo examen
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExamenDTO create(@Validated @RequestBody ExamenDTO dto) {
        ExamenEntity entity = modelMapper.map(dto, ExamenEntity.class);
        entity = examenService.createExamen(entity);
        return modelMapper.map(entity, ExamenDTO.class);
    }

    // Actualiza un examen existente
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public ExamenDTO update(@PathVariable Long id, @Validated @RequestBody ExamenDTO dto) {
        ExamenEntity entity = modelMapper.map(dto, ExamenEntity.class);
        entity = examenService.updateExamen(id, entity);
        return modelMapper.map(entity, ExamenDTO.class);
    }

    // Elimina un examen existente
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        examenService.deleteExamen(id);
    }
}
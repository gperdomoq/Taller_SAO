package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.EnfermeraDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.EnfermeraEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.EnfermeraService;

@RestController
@RequestMapping("/enfermeras")
public class EnfermeraController {

    @Autowired
    private EnfermeraService enfermeraService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public EnfermeraDTO createEnfermera(@RequestBody EnfermeraDTO enfermeraDTO) throws IllegalOperationException {
        EnfermeraEntity enfermera = modelMapper.map(enfermeraDTO, EnfermeraEntity.class);
        EnfermeraEntity createdEnfermera = enfermeraService.createEnfermera(enfermera);
        return modelMapper.map(createdEnfermera, EnfermeraDTO.class);
    }

    @GetMapping
    public ResponseEntity<List<EnfermeraDTO>> getEnfermeras() {
        List<EnfermeraEntity> enfermeras = enfermeraService.getEnfermeras();
        List<EnfermeraDTO> enfermerasDTO = enfermeras.stream().map(e -> modelMapper.map(e, EnfermeraDTO.class)).toList();
        return ResponseEntity.ok(enfermerasDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EnfermeraDTO> getEnfermeraById(@PathVariable Long id) throws EntityNotFoundException {
        EnfermeraEntity enfermera = enfermeraService.getEnfermera(id);
        EnfermeraDTO enfermeraDTO = modelMapper.map(enfermera, EnfermeraDTO.class);
        return ResponseEntity.ok(enfermeraDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EnfermeraDTO> updateEnfermera(@PathVariable Long id, @Valid @RequestBody EnfermeraDTO enfermeraDTO) throws EntityNotFoundException, IllegalOperationException {
        EnfermeraEntity enfermera = modelMapper.map(enfermeraDTO, EnfermeraEntity.class);
        EnfermeraEntity updatedEnfermera = enfermeraService.updateEnfermera(id, enfermera);
        EnfermeraDTO response = modelMapper.map(updatedEnfermera, EnfermeraDTO.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnfermera(@PathVariable Long id) throws EntityNotFoundException {
        enfermeraService.deleteEnfermera(id);
        return ResponseEntity.noContent().build();
    }
}

package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.CirujanoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirujanoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.CirujanoService;

@RestController
@RequestMapping("/cirujanos")
public class CirujanoController {

    @Autowired
    private CirujanoService cirujanoService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public CirujanoDTO createCirujano(@RequestBody CirujanoDTO cirujanoDTO) throws IllegalOperationException {
        CirujanoEntity cirujano = modelMapper.map(cirujanoDTO, CirujanoEntity.class);
        CirujanoEntity createdCirujano = cirujanoService.createCirujano(cirujano);
        return modelMapper.map(createdCirujano, CirujanoDTO.class);
    }

    @GetMapping
    public ResponseEntity<List<CirujanoDTO>> getCirujanos() {
        List<CirujanoEntity> cirujanos = cirujanoService.getCirujanos();
        List<CirujanoDTO> cirujanosDTO = cirujanos.stream().map(c -> modelMapper.map(c, CirujanoDTO.class)).toList();
        return ResponseEntity.ok(cirujanosDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CirujanoDTO> getCirujanoById(@PathVariable Long id) throws EntityNotFoundException {
        CirujanoEntity cirujano = cirujanoService.getCirujano(id);
        CirujanoDTO cirujanoDTO = modelMapper.map(cirujano, CirujanoDTO.class);
        return ResponseEntity.ok(cirujanoDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CirujanoDTO> updateCirujano(@PathVariable Long id, @Valid @RequestBody CirujanoDTO cirujanoDTO) throws EntityNotFoundException, IllegalOperationException {
        CirujanoEntity cirujano = modelMapper.map(cirujanoDTO, CirujanoEntity.class);
        CirujanoEntity updatedCirujano = cirujanoService.updateCirujano(id, cirujano);
        CirujanoDTO response = modelMapper.map(updatedCirujano, CirujanoDTO.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCirujano(@PathVariable Long id) throws EntityNotFoundException {
        cirujanoService.deleteCirujano(id);
        return ResponseEntity.noContent().build();
    }
}

package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.AnestesiologoDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.AnestesiologoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.AnestesiologoService;

@RestController
@RequestMapping("/anestesiologos")
public class AnestesiologoController {

    @Autowired
    private AnestesiologoService anestesiologoService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public AnestesiologoDTO createAnestesiologo(@RequestBody AnestesiologoDTO anestesiologoDTO) throws IllegalOperationException {
        AnestesiologoEntity anestesiologo = modelMapper.map(anestesiologoDTO, AnestesiologoEntity.class);
        AnestesiologoEntity createdAnestesiologo = anestesiologoService.createAnestesiologo(anestesiologo);
        return modelMapper.map(createdAnestesiologo, AnestesiologoDTO.class);
    }

    @GetMapping
    public ResponseEntity<List<AnestesiologoDTO>> getAnestesiologos() {
        List<AnestesiologoEntity> anestesiologos = anestesiologoService.getAnestesiologos();
        List<AnestesiologoDTO> anestesiologosDTO = anestesiologos.stream().map(a -> modelMapper.map(a, AnestesiologoDTO.class)).toList();
        return ResponseEntity.ok(anestesiologosDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AnestesiologoDTO> getAnestesiologoById(@PathVariable Long id) throws EntityNotFoundException {
        AnestesiologoEntity anestesiologo = anestesiologoService.getAnestesiologo(id);
        AnestesiologoDTO anestesiologoDTO = modelMapper.map(anestesiologo, AnestesiologoDTO.class);
        return ResponseEntity.ok(anestesiologoDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AnestesiologoDTO> updateAnestesiologo(@PathVariable Long id, @Valid @RequestBody AnestesiologoDTO anestesiologoDTO) throws EntityNotFoundException, IllegalOperationException {
        AnestesiologoEntity anestesiologo = modelMapper.map(anestesiologoDTO, AnestesiologoEntity.class);
        AnestesiologoEntity updatedAnestesiologo = anestesiologoService.updateAnestesiologo(id, anestesiologo);
        AnestesiologoDTO response = modelMapper.map(updatedAnestesiologo, AnestesiologoDTO.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnestesiologo(@PathVariable Long id) throws EntityNotFoundException {
        anestesiologoService.deleteAnestesiologo(id);
        return ResponseEntity.noContent().build();
    }
}

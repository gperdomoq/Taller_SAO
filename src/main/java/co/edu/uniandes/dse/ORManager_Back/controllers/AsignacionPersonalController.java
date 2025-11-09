package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import javax.validation.Valid;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.AsignacionPersonalDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.AsignacionPersonalEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.AsignacionPersonalService;

@RestController
@RequestMapping("/asignacionesPersonal")
public class AsignacionPersonalController {

    @Autowired
    private AsignacionPersonalService asignacionPersonalService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public AsignacionPersonalDTO createAsignacionPersonal(@RequestBody AsignacionPersonalDTO asignacionPersonalDTO) throws IllegalOperationException {
        AsignacionPersonalEntity asignacionPersonal = modelMapper.map(asignacionPersonalDTO, AsignacionPersonalEntity.class);
        AsignacionPersonalEntity createdAsignacionPersonal = asignacionPersonalService.createAsignacionPersonal(asignacionPersonal);
        return modelMapper.map(createdAsignacionPersonal, AsignacionPersonalDTO.class);
    }

    @GetMapping
    public ResponseEntity<List<AsignacionPersonalDTO>> getAsignacionesPersonal() {
        List<AsignacionPersonalEntity> asignacionesPersonal = asignacionPersonalService.getAsignacionesPersonal();
        List<AsignacionPersonalDTO> asignacionesPersonalDTO = asignacionesPersonal.stream().map(a -> modelMapper.map(a, AsignacionPersonalDTO.class)).toList();
        return ResponseEntity.ok(asignacionesPersonalDTO);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AsignacionPersonalDTO> getAsignacionPersonalById(@PathVariable Long id) throws EntityNotFoundException {
        AsignacionPersonalEntity asignacionPersonal = asignacionPersonalService.getAsignacionPersonal(id);
        AsignacionPersonalDTO asignacionPersonalDTO = modelMapper.map(asignacionPersonal, AsignacionPersonalDTO.class);
        return ResponseEntity.ok(asignacionPersonalDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AsignacionPersonalDTO> updateAsignacionPersonal(@PathVariable Long id, @Valid @RequestBody AsignacionPersonalDTO asignacionPersonalDTO) throws EntityNotFoundException, IllegalOperationException {
        AsignacionPersonalEntity asignacionPersonal = modelMapper.map(asignacionPersonalDTO, AsignacionPersonalEntity.class);
        AsignacionPersonalEntity updatedAsignacionPersonal = asignacionPersonalService.updateAsignacionPersonal(id, asignacionPersonal);
        AsignacionPersonalDTO response = modelMapper.map(updatedAsignacionPersonal, AsignacionPersonalDTO.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsignacionPersonal(@PathVariable Long id) throws EntityNotFoundException {
        asignacionPersonalService.deleteAsignacionPersonal(id);
        return ResponseEntity.noContent().build();
    }
}

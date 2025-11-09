package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.DirectivoDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.DirectivoDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.DirectivoEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.DirectivoService;

@RestController
@RequestMapping("/directivos")
public class DirectivoController {

    @Autowired
    private DirectivoService directivoService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public DirectivoDTO createDirectivo(@RequestBody DirectivoDTO dto) throws IllegalOperationException {
        DirectivoEntity entity = modelMapper.map(dto, DirectivoEntity.class);
        DirectivoEntity saved = directivoService.createDirectivo(entity);
        return modelMapper.map(saved, DirectivoDTO.class);
    }

    @GetMapping
    public List<DirectivoDTO> getDirectivos() {
        return directivoService.getDirectivos()
                .stream()
                .map(e -> modelMapper.map(e, DirectivoDTO.class))
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public DirectivoDetailDTO getDirectivo(@PathVariable Long id) throws EntityNotFoundException {
        DirectivoEntity entity = directivoService.getDirectivo(id);
        return modelMapper.map(entity, DirectivoDetailDTO.class);
    }

    @PutMapping("/{id}")
    public DirectivoDTO updateDirectivo(@PathVariable Long id, @RequestBody DirectivoDTO dto)
            throws EntityNotFoundException, IllegalOperationException {
        DirectivoEntity entity = modelMapper.map(dto, DirectivoEntity.class);
        DirectivoEntity updated = directivoService.updateDirectivo(id, entity);
        return modelMapper.map(updated, DirectivoDTO.class);
    }

    @DeleteMapping("/{id}")
    public void deleteDirectivo(@PathVariable Long id) throws EntityNotFoundException {
        directivoService.deleteDirectivo(id);
    }
}



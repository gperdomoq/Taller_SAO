package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.*;
import co.edu.uniandes.dse.ORManager_Back.entities.InstrumentoEntity;
import co.edu.uniandes.dse.ORManager_Back.services.InstrumentoService;


@RestController
@RequestMapping("/instrumentos")
public class InstrumentoController {


    @Autowired private InstrumentoService service;
    @Autowired private ModelMapper modelMapper;

    // Busca y lista todos los instrumentos
    @ResponseStatus(HttpStatus.OK)
    @GetMapping
    public List<InstrumentoDTO> list(){
        return service.getInstrumentos().stream()
                .map(e -> modelMapper.map(e, InstrumentoDTO.class)).toList();
    }

    // Busca un instrumento por id
    @ResponseStatus(HttpStatus.OK)
    @GetMapping("/{id}")
    public InstrumentoDetailDTO find(@PathVariable Long id){
        return modelMapper.map(service.getInstrumento(id), InstrumentoDetailDTO.class);
    }

    // Crea un nuevo instrumento
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InstrumentoDTO create(@RequestBody @Validated InstrumentoDTO dto){
        InstrumentoEntity e = modelMapper.map(dto, InstrumentoEntity.class);
        return modelMapper.map(service.createInstrumento(e), InstrumentoDTO.class);
    }

    // Actualiza un instrumento existente
    @ResponseStatus(HttpStatus.OK)
    @PutMapping("/{id}")
    public InstrumentoDTO update(@PathVariable Long id,
                                 @RequestBody @Validated InstrumentoDTO dto){
        InstrumentoEntity e = modelMapper.map(dto, InstrumentoEntity.class);
        return modelMapper.map(service.updateInstrumento(id, e), InstrumentoDTO.class);
    }

    // Elimina un instrumento por id
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        service.deleteInstrumento(id);
    }
}
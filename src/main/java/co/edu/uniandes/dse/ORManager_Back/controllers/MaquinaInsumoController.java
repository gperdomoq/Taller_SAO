package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.*;
import co.edu.uniandes.dse.ORManager_Back.entities.MaquinaInsumoEntity;
import co.edu.uniandes.dse.ORManager_Back.services.MaquinaInsumoService;


@RestController
@RequestMapping("/maquinas-insumo")
public class MaquinaInsumoController {


    @Autowired private MaquinaInsumoService service;
    @Autowired private ModelMapper modelMapper;


    // Busca y lista todas las maquinas insumo
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<MaquinaInsumoDTO> list(){
        return service.getMaquinasInsumo().stream()
                .map(e -> modelMapper.map(e, MaquinaInsumoDTO.class)).toList();
    }

    // Busca una maquina insumo por id
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MaquinaInsumoDetailDTO find(@PathVariable Long id){
        return modelMapper.map(service.getMaquinaInsumo(id), MaquinaInsumoDetailDTO.class);
    }

    // Crea una nueva maquina insumo
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaquinaInsumoDTO create(@RequestBody @Validated MaquinaInsumoDTO dto){
        MaquinaInsumoEntity e = modelMapper.map(dto, MaquinaInsumoEntity.class);
        return modelMapper.map(service.createMaquinaInsumo(e), MaquinaInsumoDTO.class);
    }

    // Actualiza una maquina insumo existente
    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MaquinaInsumoDTO update(@PathVariable Long id,
                                   @RequestBody @Validated MaquinaInsumoDTO dto){
        MaquinaInsumoEntity e = modelMapper.map(dto, MaquinaInsumoEntity.class);
        return modelMapper.map(service.updateMaquinaInsumo(id, e), MaquinaInsumoDTO.class);
    }

    // Elimina una maquina insumo por id
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id){
        service.deleteMaquinaInsumo(id);
    }
}
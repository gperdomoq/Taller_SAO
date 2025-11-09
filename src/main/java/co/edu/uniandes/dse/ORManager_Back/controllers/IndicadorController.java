package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;

import co.edu.uniandes.dse.ORManager_Back.services.IndicadorService;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;


import co.edu.uniandes.dse.ORManager_Back.dto.IndicadorDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.IndicadorEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.List;



@RestController
@RequestMapping("/indicadores")
public class IndicadorController {

    @Autowired
    private IndicadorService indicadorService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    public IndicadorDTO createIndicador(@RequestBody IndicadorDTO indicadorDTO) throws IllegalOperationException, EntityNotFoundException{
        IndicadorEntity indicadorEntity = modelMapper.map(indicadorDTO, IndicadorEntity.class);
        IndicadorEntity createdIndicador = indicadorService.createIndicador(indicadorEntity);
        return modelMapper.map(createdIndicador, IndicadorDTO.class);
    }

    @PutMapping(value = "/{id}")
    public IndicadorDTO updateIndicador(@PathVariable Long id, @RequestBody IndicadorDTO indicadorDTO) throws IllegalOperationException, EntityNotFoundException{
        IndicadorEntity indicadorEntity = modelMapper.map(indicadorDTO, IndicadorEntity.class);
        IndicadorEntity updatedIndicador = indicadorService.updateIndicador(id, indicadorEntity);
        return modelMapper.map(updatedIndicador, IndicadorDTO.class);
    }

    @DeleteMapping(value = "/{id}")
    public void deleteIndicador(@PathVariable Long id) throws IllegalOperationException, EntityNotFoundException{
        indicadorService.deleteIndicador(id);
    }

    @GetMapping
    public List<IndicadorDTO> findAll() {
        List<IndicadorEntity> indicadores = indicadorService.getIndicadores();
        return modelMapper.map(indicadores, new TypeToken<List<IndicadorDTO>>(){}.getType());
    }

    @GetMapping(value = "/{id}")
    public IndicadorDTO findOne(@PathVariable Long id) throws EntityNotFoundException{
        IndicadorEntity indicadorEntity = indicadorService.getIndicador(id);
        return modelMapper.map(indicadorEntity, IndicadorDTO.class);
    }

}

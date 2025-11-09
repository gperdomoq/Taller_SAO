package co.edu.uniandes.dse.ORManager_Back.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.CirugiaService;
import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;


import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import java.util.List;

@RestController
@RequestMapping("/cirugias")
public class CirugiaController {

    @Autowired
    private CirugiaService cirugiaService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public CirugiaDTO createCirugia(@RequestBody CirugiaDTO cirugiaDTO) throws IllegalOperationException, EntityNotFoundException{
        CirugiaEntity cirugiaEntity = modelMapper.map(cirugiaDTO, CirugiaEntity.class);
        CirugiaEntity createdCirugia = cirugiaService.createCirugia(cirugiaEntity);
        return modelMapper.map(createdCirugia, CirugiaDTO.class);
    }
    
    @PutMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public CirugiaDTO updateCirugia(@PathVariable Long id, @RequestBody CirugiaDTO cirugiaDTO) throws IllegalOperationException, EntityNotFoundException{
        CirugiaEntity cirugiaEntity = modelMapper.map(cirugiaDTO, CirugiaEntity.class);
        CirugiaEntity updatedCirugia = cirugiaService.updateCirugia(id, cirugiaEntity);
        return modelMapper.map(updatedCirugia, CirugiaDTO.class);
    }

    @DeleteMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    public void deleteCirugia(@PathVariable Long id) throws EntityNotFoundException{
        cirugiaService.deleteCirugia(id);
    }

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    public List<CirugiaDTO> findAll(){
        List<CirugiaEntity> cirugias = cirugiaService.getCirugias();
        return modelMapper.map(cirugias, new TypeToken<List<CirugiaDetailDTO>>(){}.getType());
        
    }

    @GetMapping(value = "/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    public CirugiaDetailDTO findOne(@PathVariable Long id) throws EntityNotFoundException{
        CirugiaEntity cirugiaEntity = cirugiaService.getCirugia(id);
        return modelMapper.map(cirugiaEntity, CirugiaDetailDTO.class);
    }


}

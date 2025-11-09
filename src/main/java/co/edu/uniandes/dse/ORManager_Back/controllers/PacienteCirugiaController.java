package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDetailDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.services.PacienteCirugiaService;

@RestController
@RequestMapping("/pacientes/{pacienteId}/cirugias")
public class PacienteCirugiaController {

    @Autowired
    private PacienteCirugiaService pacienteCirugiaService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/{cirugiaId}")
    public CirugiaDTO addCirugia(@PathVariable Long pacienteId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        CirugiaEntity entity = pacienteCirugiaService.addCirugia(pacienteId, cirugiaId);
        return modelMapper.map(entity, CirugiaDTO.class);
    }

    @GetMapping
    public List<CirugiaDTO> getCirugias(@PathVariable Long pacienteId) throws EntityNotFoundException {
        return pacienteCirugiaService.getCirugias(pacienteId)
                .stream()
                .map(e -> modelMapper.map(e, CirugiaDTO.class)).toList();
    }

    @GetMapping("/{cirugiaId}")
    public CirugiaDetailDTO getCirugia(@PathVariable Long pacienteId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        CirugiaEntity entity = pacienteCirugiaService.getCirugia(pacienteId, cirugiaId);
        return modelMapper.map(entity, CirugiaDetailDTO.class);
    }

    @PutMapping
    public List<CirugiaDTO> replaceCirugias(@PathVariable Long pacienteId, @RequestBody List<Long> cirugiaIds) throws EntityNotFoundException {
        return pacienteCirugiaService.replaceCirugias(pacienteId, cirugiaIds)
                .stream()
                .map(e -> modelMapper.map(e, CirugiaDTO.class))
                .collect(Collectors.toList());
    }

    @DeleteMapping("/{cirugiaId}")
    public void removeCirugia(@PathVariable Long pacienteId, @PathVariable Long cirugiaId) throws EntityNotFoundException {
        pacienteCirugiaService.removeCirugia(pacienteId, cirugiaId);
    }
}



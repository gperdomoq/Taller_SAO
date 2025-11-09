package co.edu.uniandes.dse.ORManager_Back.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.edu.uniandes.dse.ORManager_Back.dto.CirugiaDTO;
import co.edu.uniandes.dse.ORManager_Back.entities.CirugiaEntity;
import co.edu.uniandes.dse.ORManager_Back.exceptions.EntityNotFoundException;
import co.edu.uniandes.dse.ORManager_Back.exceptions.IllegalOperationException;
import co.edu.uniandes.dse.ORManager_Back.services.TurnoCirugiaService;

@RestController
@RequestMapping("/turnos/{turnoId}/cirugias")
public class TurnoCirugiaController {

    @Autowired
    private TurnoCirugiaService turnoCirugiaService;

    @Autowired
    private ModelMapper modelMapper;

    // Asignar una cirugía a un turno
    @PostMapping("/{cirugiaId}")
    @ResponseStatus(HttpStatus.OK)
    public CirugiaDTO addCirugia(@PathVariable Long turnoId, @PathVariable Long cirugiaId)
            throws EntityNotFoundException, IllegalOperationException {
        CirugiaEntity cirugia = turnoCirugiaService.addCirugia(turnoId, cirugiaId);
        return modelMapper.map(cirugia, CirugiaDTO.class);
    }

    // Listar todas las cirugías de un turno
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<CirugiaDTO> getCirugias(@PathVariable Long turnoId) throws EntityNotFoundException {
        return turnoCirugiaService.getCirugias(turnoId)
                .stream()
                .map(c -> modelMapper.map(c, CirugiaDTO.class))
                .collect(Collectors.toList());
    }

    // Obtener una cirugía específica asociada a un turno
    @GetMapping("/{cirugiaId}")
    @ResponseStatus(HttpStatus.OK)
    public CirugiaDTO getCirugia(@PathVariable Long turnoId, @PathVariable Long cirugiaId)
            throws EntityNotFoundException, IllegalOperationException {
        CirugiaEntity cirugia = turnoCirugiaService.getCirugia(turnoId, cirugiaId);
        return modelMapper.map(cirugia, CirugiaDTO.class);
    }

    // Reemplazar la lista de cirugías de un turno
    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public List<CirugiaDTO> replaceCirugias(@PathVariable Long turnoId, @RequestBody List<CirugiaDTO> cirugiasDTO)
            throws EntityNotFoundException, IllegalOperationException {
        List<CirugiaEntity> cirugias = cirugiasDTO.stream()
                .map(dto -> modelMapper.map(dto, CirugiaEntity.class))
                .collect(Collectors.toList());
        return turnoCirugiaService.replaceCirugias(turnoId, cirugias)
                .stream()
                .map(c -> modelMapper.map(c, CirugiaDTO.class))
                .collect(Collectors.toList());
    }

    // Eliminar una cirugía de un turno
    @DeleteMapping("/{cirugiaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeCirugia(@PathVariable Long turnoId, @PathVariable Long cirugiaId)
            throws EntityNotFoundException {
        turnoCirugiaService.removeCirugia(turnoId, cirugiaId);
    }
}
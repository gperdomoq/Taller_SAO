package co.edu.uniandes.dse.ORManager_Back.dto;
import java.time.LocalDate;
import java.time.LocalTime;

import lombok.Data;

import co.edu.uniandes.dse.ORManager_Back.entities.EstadoCirugiaEntity;

@Data
public class CirugiaDTO {
    private Long id;
    private String procedimiento;
    private boolean urgente;
    private LocalDate fecha; 
    private LocalTime horaInicio; 
    private LocalTime horaFin; 
    private LocalTime horaInicioReal;
    private LocalTime horaFinReal;
    private EstadoCirugiaEntity estado;
    private  int duracionEstimadaMin; 
    private int duracionRealMin; 
    
    private QuirofanoDTO quirofano;

    private PacienteDTO paciente;

    private AgendaCirugiaDTO agenda;

}

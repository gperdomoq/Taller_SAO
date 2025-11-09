package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.Date;

import lombok.Data;

@Data
public class InsumoDTO {

    private Long id;
    private String tipoInsumo;
    private int cantidad;
    private Date fecha;
    
}
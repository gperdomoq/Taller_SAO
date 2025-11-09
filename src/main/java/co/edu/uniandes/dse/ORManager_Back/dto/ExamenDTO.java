package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.Date;

import lombok.Data;

@Data
public class ExamenDTO {
    
    private Long id;
    private String tipo;
    private Date fecha;
    private String resultadoResumen;
    private String uriArchivo;
    
}

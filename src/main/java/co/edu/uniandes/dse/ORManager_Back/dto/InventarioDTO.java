package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class InventarioDTO {

    private Long id;
    private int cantidadDisponible;
    private int puntoReposicion;
    
}

package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class EquipoDTO {
    
    enum ESTADOEQUIPO {
        DISPONIBLE, OCUPADO, MANTENIMIENTO
    }

    private Long id;

    private String codigoInventario;

    private String nombre;
    private String tipo;
    private ESTADOEQUIPO estado;

}

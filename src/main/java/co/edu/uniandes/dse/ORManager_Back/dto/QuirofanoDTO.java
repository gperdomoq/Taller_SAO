package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class QuirofanoDTO {

    private Long id;
    
    enum ESTADO {
        DISPONIBLE, OCUPADO, MANTENIMIENTO, LIMPIEZA
    }

    enum TIPO {
        GENERAL, ORTOPEDIA, PEDIATRIA, URGENCIAS, TRANSPLANTES
    }

    private String nombre;
    private String ubicacion;
    private TIPO tipo;
    private ESTADO estado;

}

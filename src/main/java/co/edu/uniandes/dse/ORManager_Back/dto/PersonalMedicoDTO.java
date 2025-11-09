package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class PersonalMedicoDTO {
    private Long id;
    private String nombre;
    private String contacto;
    private String especialidad;
    private boolean disponible;
    
}

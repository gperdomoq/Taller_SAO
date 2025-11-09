package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class UsuarioSistemaDTO {

    public enum RolSistema 
    {
    ADMINISTRADOR, PERSONAL_APOYO, CIRUJANO, ANESTESIOLOGO, ENFERMERA, DIRECTIVO
    }

    private Long id;
    private String username;
    private String hashPassword;
    private RolSistema rol;
    private boolean activo;

    
}

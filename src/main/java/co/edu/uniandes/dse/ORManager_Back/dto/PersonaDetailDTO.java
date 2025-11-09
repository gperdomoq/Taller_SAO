package co.edu.uniandes.dse.ORManager_Back.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class PersonaDetailDTO  extends PersonaDTO {
    
    private List<UsuarioSistemaDTO> usuariosSistema = new ArrayList<>();
}

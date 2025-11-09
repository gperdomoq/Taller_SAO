package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class AdministradorDetailDTO extends AdministradorDTO {
    private AgendaCirugiaDTO agenda;
}

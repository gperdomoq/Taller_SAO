package co.edu.uniandes.dse.ORManager_Back.dto;

import java.sql.Date;

import lombok.Data;

@Data
public class MaquinaInsumoDTO extends InsumoDTO {

    private Date fechaMantenimiento;
    private boolean portatil;
}

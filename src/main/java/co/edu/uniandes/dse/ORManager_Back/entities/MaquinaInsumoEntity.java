package co.edu.uniandes.dse.ORManager_Back.entities;

import java.sql.Date;

import jakarta.persistence.Entity;

import lombok.Data;


@Data
@Entity
public class MaquinaInsumoEntity extends InsumoEntity {

    private Date fechaMantenimiento;
    private boolean portatil;

}

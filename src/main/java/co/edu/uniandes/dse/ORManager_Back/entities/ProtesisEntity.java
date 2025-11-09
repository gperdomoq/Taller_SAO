package co.edu.uniandes.dse.ORManager_Back.entities;

import jakarta.persistence.Entity;
import lombok.Data;

@Data
@Entity
public class ProtesisEntity extends InsumoEntity{
    private String dimension;
    private String material;
    private String referencia;
}
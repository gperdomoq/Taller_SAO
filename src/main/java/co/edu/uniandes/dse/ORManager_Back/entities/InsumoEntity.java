package co.edu.uniandes.dse.ORManager_Back.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.ManyToOne;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
@Inheritance(strategy = InheritanceType.JOINED)

public class InsumoEntity extends BaseEntity{

    enum TIPOINSUMO {
        IMPLANTE, DESECHABLE, MAQUINARIA
    }

    private String nombre;
    private String unidad;
    private TIPOINSUMO tipo;

    @PodamExclude
    @ManyToOne
    private InventarioEntity inventario;
}


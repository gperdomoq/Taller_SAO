package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class InventarioEntity extends BaseEntity {
    
    private int cantidadDisponible;
    private int puntoReposicion;


    @PodamExclude
    @OneToMany(mappedBy = "inventario")
    private List<SolicitudInsumoEntity> solicitudesInsumo = new ArrayList<>();

    @PodamExclude
    @OneToMany(mappedBy = "inventario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InsumoEntity> insumos;
}

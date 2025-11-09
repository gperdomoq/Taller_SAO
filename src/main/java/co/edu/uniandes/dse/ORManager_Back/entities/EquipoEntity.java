package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class EquipoEntity extends BaseEntity{

    public enum ESTADOEQUIPO {
        DISPONIBLE, OCUPADO, MANTENIMIENTO
    }

    @Column(nullable = false, unique = true)
    private String codigoInventario;

    private String nombre;
    private String tipo;

    @Enumerated(EnumType.STRING)
    private ESTADOEQUIPO estado;

    @PodamExclude
    @OneToMany(mappedBy = "equipo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AsignacionEquipoEntity> asignaciones = new ArrayList<>();

    @PodamExclude
    @ManyToMany(mappedBy = "equipos")
    private List<PersonalApoyoEntity> personalApoyo = new ArrayList<>();
}

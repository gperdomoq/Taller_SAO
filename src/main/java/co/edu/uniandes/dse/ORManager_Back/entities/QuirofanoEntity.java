package co.edu.uniandes.dse.ORManager_Back.entities;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;

import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class QuirofanoEntity extends BaseEntity{
    
    enum ESTADO {
        DISPONIBLE, OCUPADO, MANTENIMIENTO, LIMPIEZA
    }

    enum TIPO {
        GENERAL, ORTOPEDIA, PEDIATRIA, URGENCIAS, TRANSPLANTES
    }

    @Column(nullable = false, unique = true)
    private String nombre;
    private String ubicacion;

    @Enumerated(EnumType.STRING)
    private TIPO tipo;

    @Enumerated(EnumType.STRING)
    private ESTADO estado;

    @PodamExclude
    @OneToMany(mappedBy = "quirofano", fetch = FetchType.LAZY)
    private List<CirugiaEntity> cirugias = new ArrayList<>();

    @PodamExclude
    @ManyToMany(mappedBy = "quirofanos")
    private List<PersonalApoyoEntity> personalApoyo = new ArrayList<>();


}

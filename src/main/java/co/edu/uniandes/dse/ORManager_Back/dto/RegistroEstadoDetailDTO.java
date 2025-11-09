package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

@Data
public class RegistroEstadoDetailDTO extends RegistroEstadoDTO {
    private EnfermeraDTO enfermera; 
    private CirugiaDTO cirugia;

    @Data
    public static class EnfermeraDTO {
        private Long id;
        private String nombre;
        private String contacto;
    }

    @Data
    public static class CirugiaDTO {
        private Long id;
        private String procedimiento;
    }
}

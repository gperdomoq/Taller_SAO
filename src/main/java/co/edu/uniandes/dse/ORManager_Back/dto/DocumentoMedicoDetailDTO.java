// DocumentoMedicoDetailDTO.java
package co.edu.uniandes.dse.ORManager_Back.dto;

import lombok.Data;

/**
 * Por ahora hereda todo; cuando el equipo entregue PacienteDTO/CirugiaDTO,
 * aquí podemos anidar esos objetos.
 */
@Data
public class DocumentoMedicoDetailDTO extends DocumentoMedicoDTO {
    private PacienteDTO paciente; 
    private CirugiaDTO cirugia;
}

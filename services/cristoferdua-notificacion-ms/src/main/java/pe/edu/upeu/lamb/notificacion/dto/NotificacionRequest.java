package pe.edu.upeu.lamb.notificacion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionRequest {

    @NotBlank
    @Size(max = 40)
    private String referencia;

    @NotBlank
    @Size(max = 120)
    private String destinatario;

    @NotBlank
    @Size(max = 20)
    private String canal;

    @NotBlank
    @Size(max = 255)
    private String mensaje;
}

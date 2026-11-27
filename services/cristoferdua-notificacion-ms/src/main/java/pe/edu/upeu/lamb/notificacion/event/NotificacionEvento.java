package pe.edu.upeu.lamb.notificacion.event;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionEvento {

    private String tipo;
    private String referencia;
    private String destinatario;
    private String canal;
    private String mensaje;
    private Long timestamp;
}

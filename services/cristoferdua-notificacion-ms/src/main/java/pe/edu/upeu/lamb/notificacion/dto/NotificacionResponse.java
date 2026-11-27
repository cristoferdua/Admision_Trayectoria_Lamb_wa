package pe.edu.upeu.lamb.notificacion.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificacionResponse {

    private Long id;
    private String referencia;
    private String destinatario;
    private String canal;
    private String mensaje;
    private String estado;
    private LocalDateTime creadoEn;
}

package pe.edu.upeu.lamb.notificacion.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "notificaciones")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notificacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "referencia", nullable = false, length = 40, unique = true)
    private String referencia;

    @Column(name = "destinatario", nullable = false, length = 120)
    private String destinatario;

    @Column(name = "canal", nullable = false, length = 20)
    private String canal;

    @Column(name = "mensaje", nullable = false, length = 255)
    private String mensaje;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoNotificacion estado;

    @Column(name = "creado_en", nullable = false, insertable = false, updatable = false)
    private LocalDateTime creadoEn;
}

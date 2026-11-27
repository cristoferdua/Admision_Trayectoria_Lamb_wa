package pe.edu.upeu.lamb.notificacion.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.upeu.lamb.notificacion.dto.NotificacionResponse;
import pe.edu.upeu.lamb.notificacion.entity.EstadoNotificacion;
import pe.edu.upeu.lamb.notificacion.entity.Notificacion;
import pe.edu.upeu.lamb.notificacion.event.NotificacionEvento;
import pe.edu.upeu.lamb.notificacion.messaging.NotificacionEventosProducer;
import pe.edu.upeu.lamb.notificacion.repository.NotificacionRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacionService {

    private static final String DESTINATARIO_INVALIDO = "INVALIDO";

    private final NotificacionRepository repository;
    private final NotificacionEventosProducer producer;

    @Transactional(readOnly = true)
    public List<NotificacionResponse> listar() {
        return repository.findAllByOrderByIdDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void procesarSaga(NotificacionEvento evento) {
        // 1) Idempotencia: si la referencia ya existe, se ignora el mensaje.
        if (repository.existsByReferencia(evento.getReferencia())) {
            log.warn("component=saga referencia={} status=ignored motivo=\"referencia duplicada\"",
                    evento.getReferencia());
            return;
        }

        // 2) Estado inicial PENDIENTE.
        Notificacion notificacion = repository.saveAndFlush(Notificacion.builder()
                .referencia(evento.getReferencia())
                .destinatario(evento.getDestinatario())
                .canal(evento.getCanal())
                .mensaje(evento.getMensaje())
                .estado(EstadoNotificacion.PENDIENTE)
                .build());

        // 3) Camino feliz o compensacion.
        boolean falla = DESTINATARIO_INVALIDO.equals(evento.getDestinatario());
        notificacion.setEstado(falla ? EstadoNotificacion.CANCELADA : EstadoNotificacion.ENVIADA);
        repository.save(notificacion);

        NotificacionEvento resultado = NotificacionEvento.builder()
                .tipo(falla ? "notificacion.fallida" : "notificacion.enviada")
                .referencia(notificacion.getReferencia())
                .destinatario(notificacion.getDestinatario())
                .canal(notificacion.getCanal())
                .mensaje(notificacion.getMensaje())
                .timestamp(System.currentTimeMillis())
                .build();
        producer.publicar(resultado);

        log.info("component=saga referencia={} estado={} status=processed",
                notificacion.getReferencia(), notificacion.getEstado());
    }

    private NotificacionResponse toResponse(Notificacion n) {
        return NotificacionResponse.builder()
                .id(n.getId())
                .referencia(n.getReferencia())
                .destinatario(n.getDestinatario())
                .canal(n.getCanal())
                .mensaje(n.getMensaje())
                .estado(n.getEstado().name())
                .creadoEn(n.getCreadoEn())
                .build();
    }
}

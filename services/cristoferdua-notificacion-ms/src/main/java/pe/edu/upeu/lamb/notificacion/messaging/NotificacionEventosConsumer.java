package pe.edu.upeu.lamb.notificacion.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import pe.edu.upeu.lamb.notificacion.event.NotificacionEvento;
import pe.edu.upeu.lamb.notificacion.service.NotificacionService;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionEventosConsumer {

    private static final String SOLICITADA = "notificacion.solicitada";

    private final NotificacionService service;

    @KafkaListener(
            topics = "${app.kafka.topic.eventos}",
            properties = "spring.json.value.default.type=pe.edu.upeu.lamb.notificacion.event.NotificacionEvento")
    public void alRecibir(NotificacionEvento evento) {
        if (!SOLICITADA.equals(evento.getTipo())) {
            log.debug("component=consumer tipo={} referencia={} status=ignored",
                    evento.getTipo(), evento.getReferencia());
            return;
        }
        service.procesarSaga(evento);
    }
}

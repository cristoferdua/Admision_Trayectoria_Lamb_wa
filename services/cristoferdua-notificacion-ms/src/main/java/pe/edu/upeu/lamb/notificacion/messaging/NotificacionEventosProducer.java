package pe.edu.upeu.lamb.notificacion.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import pe.edu.upeu.lamb.notificacion.event.NotificacionEvento;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacionEventosProducer {

    private final KafkaTemplate<String, NotificacionEvento> kafkaTemplate;

    @Value("${app.kafka.topic.eventos}")
    private String topic;

    /**
     * Publica el evento. Si hay una transaccion abierta, espera al commit
     * para no avisar algo que luego se revierte.
     */
    public void publicar(NotificacionEvento evento) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    enviar(evento);
                }
            });
        } else {
            enviar(evento);
        }
    }

    private void enviar(NotificacionEvento evento) {
        kafkaTemplate.send(topic, evento.getReferencia(), evento)
                .whenComplete((resultado, ex) -> {
                    if (ex != null) {
                        log.error("component=producer topic={} referencia={} status=error error=\"{}\"",
                                topic, evento.getReferencia(), ex.getMessage());
                        return;
                    }
                    log.info("component=producer topic={} partition={} offset={} tipo={} referencia={} status=published",
                            resultado.getRecordMetadata().topic(),
                            resultado.getRecordMetadata().partition(),
                            resultado.getRecordMetadata().offset(),
                            evento.getTipo(), evento.getReferencia());
                });
    }
}

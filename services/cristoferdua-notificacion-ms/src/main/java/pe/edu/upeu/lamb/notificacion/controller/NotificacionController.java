package pe.edu.upeu.lamb.notificacion.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.upeu.lamb.notificacion.dto.NotificacionRequest;
import pe.edu.upeu.lamb.notificacion.dto.NotificacionResponse;
import pe.edu.upeu.lamb.notificacion.event.NotificacionEvento;
import pe.edu.upeu.lamb.notificacion.messaging.NotificacionEventosProducer;
import pe.edu.upeu.lamb.notificacion.service.NotificacionService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notificaciones")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionEventosProducer producer;
    private final NotificacionService service;

    /**
     * Recibe los datos, publica notificacion.solicitada y responde 202.
     * No guarda nada: el guardado lo hace el consumidor.
     */
    @PostMapping
    public ResponseEntity<Void> solicitar(@Valid @RequestBody NotificacionRequest request) {
        NotificacionEvento evento = NotificacionEvento.builder()
                .tipo("notificacion.solicitada")
                .referencia(request.getReferencia())
                .destinatario(request.getDestinatario())
                .canal(request.getCanal())
                .mensaje(request.getMensaje())
                .timestamp(System.currentTimeMillis())
                .build();
        producer.publicar(evento);
        return ResponseEntity.accepted().build();
    }

    @GetMapping
    public List<NotificacionResponse> listar() {
        return service.listar();
    }
}

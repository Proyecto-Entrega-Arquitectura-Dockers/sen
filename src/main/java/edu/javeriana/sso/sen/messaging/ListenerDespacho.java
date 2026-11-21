package edu.javeriana.sso.sen.messaging;

import edu.javeriana.sso.sen.messaging.Mensajes.CompraPagada;
import edu.javeriana.sso.sen.messaging.Mensajes.RespuestaIntegracion;
import edu.javeriana.sso.sen.service.SrvGenerarDespacho;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consume RabbitMQ_SEN, genera el despacho y confirma. */
@Component
public class ListenerDespacho {

    private static final Logger log = LoggerFactory.getLogger(ListenerDespacho.class);

    private final SrvGenerarDespacho srv;
    private final Template_GenerarDespacho template;

    public ListenerDespacho(SrvGenerarDespacho srv, Template_GenerarDespacho template) {
        this.srv = srv;
        this.template = template;
    }

    @RabbitListener(queues = "${sen.cola.entrada}")
    public void recibir(String cuerpo) {
        CompraPagada compra;
        try {
            compra = Json.deTexto(cuerpo, CompraPagada.class);
        } catch (RuntimeException e) {
            // Mensaje ilegible: no reencolar (evita el bucle infinito de reentrega)
            log.error("Mensaje inválido en RabbitMQ_SEN: {}", cuerpo, e);
            throw new AmqpRejectAndDontRequeueException("JSON inválido", e);
        }
        log.info("Compra pagada recibida para despacho: {}", compra.numeroCompra());
        RespuestaIntegracion respuesta = srv.generarDespacho(compra);
        template.publicar(respuesta);
        log.info("Respuesta SEN publicada: {} -> {}", respuesta.numeroCompra(), respuesta.estado());
    }
}

package edu.javeriana.sso.sen.messaging;

import edu.javeriana.sso.sen.messaging.Mensajes.RespuestaIntegracion;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Publica la confirmación en RabbitMQ_RespuestaSEN (la consume GestionCompras.ListenerSEN). */
@Component
public class Template_GenerarDespacho {

    private final RabbitTemplate rabbit;
    private final String colaRespuesta;

    public Template_GenerarDespacho(RabbitTemplate rabbit, @Value("${sen.cola.respuesta}") String colaRespuesta) {
        this.rabbit = rabbit;
        this.colaRespuesta = colaRespuesta;
    }

    public void publicar(RespuestaIntegracion respuesta) {
        rabbit.convertAndSend(colaRespuesta, Json.aTexto(respuesta));
    }
}

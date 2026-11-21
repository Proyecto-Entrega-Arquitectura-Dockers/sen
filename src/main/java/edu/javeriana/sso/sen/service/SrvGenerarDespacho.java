package edu.javeriana.sso.sen.service;

import edu.javeriana.sso.sen.messaging.Mensajes.CompraPagada;
import edu.javeriana.sso.sen.messaging.Mensajes.RespuestaIntegracion;
import edu.javeriana.sso.sen.model.Despacho;
import edu.javeriana.sso.sen.repo.RepoDespachosSEN;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SrvGenerarDespacho {

    private static final String SISTEMA = "SEN";

    private final RepoDespachosSEN repo;
    private final int diasEntrega;

    public SrvGenerarDespacho(RepoDespachosSEN repo, @Value("${sen.dias-entrega}") int diasEntrega) {
        this.repo = repo;
        this.diasEntrega = diasEntrega;
    }

    /** Programa el envío de una compra pagada. Idempotente por numeroCompra. */
    @Transactional
    public RespuestaIntegracion generarDespacho(CompraPagada compra) {
        Optional<Despacho> previo = repo.findById(compra.numeroCompra());
        if (previo.isPresent()) {
            Despacho d = previo.get();
            return new RespuestaIntegracion(compra.numeroCompra(), SISTEMA, resultado(d), d.getDetalle());
        }

        Despacho d;
        if (compra.direccionEnvio() == null || compra.direccionEnvio().isBlank()) {
            d = new Despacho(compra.numeroCompra(), compra.cedula(), null, null, null,
                    "ERROR", "La compra no trae dirección de envío", Instant.now());
        } else {
            String guia = "GUIA-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            LocalDate entrega = LocalDate.now().plusDays(diasEntrega);
            d = new Despacho(compra.numeroCompra(), compra.cedula(), compra.direccionEnvio(), guia, entrega,
                    "PROGRAMADO", "Despacho programado, guía " + guia + ", entrega estimada " + entrega, Instant.now());
        }
        repo.save(d);
        return new RespuestaIntegracion(compra.numeroCompra(), SISTEMA, resultado(d), d.getDetalle());
    }

    private static String resultado(Despacho d) {
        return "PROGRAMADO".equals(d.getEstado()) ? "OK" : "ERROR";
    }
}

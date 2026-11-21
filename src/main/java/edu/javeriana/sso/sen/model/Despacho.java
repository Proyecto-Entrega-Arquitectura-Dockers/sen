package edu.javeriana.sso.sen.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.Instant;
import java.time.LocalDate;

/** Despacho programado por compra. numeroCompra es la llave: da idempotencia. */
@Entity
public class Despacho {
    @Id
    private String numeroCompra;
    private String cedula;
    private String direccionEnvio;
    private String guia;
    private LocalDate fechaEstimadaEntrega;
    private String estado;      // PROGRAMADO | ERROR
    private String detalle;
    private Instant creadoEn;

    protected Despacho() {}

    public Despacho(String numeroCompra, String cedula, String direccionEnvio, String guia,
                    LocalDate fechaEstimadaEntrega, String estado, String detalle, Instant creadoEn) {
        this.numeroCompra = numeroCompra;
        this.cedula = cedula;
        this.direccionEnvio = direccionEnvio;
        this.guia = guia;
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
        this.estado = estado;
        this.detalle = detalle;
        this.creadoEn = creadoEn;
    }

    public String getNumeroCompra() { return numeroCompra; }
    public String getCedula() { return cedula; }
    public String getDireccionEnvio() { return direccionEnvio; }
    public String getGuia() { return guia; }
    public LocalDate getFechaEstimadaEntrega() { return fechaEstimadaEntrega; }
    public String getEstado() { return estado; }
    public String getDetalle() { return detalle; }
    public Instant getCreadoEn() { return creadoEn; }
}

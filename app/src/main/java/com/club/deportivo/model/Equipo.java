package com.club.deportivo.model;

/**
 * Representa un equipo deportivo inscrito o registrable.
 */
public class Equipo {
    public long idEquipo;
    public String dniDelegado;
    public String nombre;
    public String logotipoUrl;
    public EstadoEquipo estado = EstadoEquipo.ACTIVO;

    /** Datos opcionales del delegado obtenidos por JOIN para UI */
    public String delegadoNombre;
}

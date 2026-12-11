package com.club.deportivo.model;

/**
 * Entidad intermedia para la inscripción de un equipo en un campeonato.
 */
public class InscripcionEquipo {
    public long idCampeonato;
    public long idEquipo;
    public String fechaInscripcion;
    public long registradoPor;

    /** Datos adicionales para vistas */
    public String equipoNombre;
    public String campeonatoDenominacion;
}

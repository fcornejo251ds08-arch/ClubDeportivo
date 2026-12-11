package com.club.deportivo.model;

/**
 * Estado actual de un equipo en el campeonato.
 */
public enum EstadoEquipo {
    ACTIVO,
    INACTIVO,
    RETIRADO;

    public static EstadoEquipo desdeBd(String valor) {
        if (valor == null) return ACTIVO;
        try {
            return valueOf(valor);
        } catch (IllegalArgumentException e) {
            return ACTIVO;
        }
    }
}

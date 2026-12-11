package com.club.deportivo.model;

/**
 * Estado actual de un campeonato.
 */
public enum EstadoCampeonato {
    REGISTRANDO,
    EN_CURSO,
    FINALIZADO,
    CANCELADO;

    public static EstadoCampeonato desdeBd(String valor) {
        if (valor == null) return REGISTRANDO;
        try {
            return valueOf(valor);
        } catch (IllegalArgumentException e) {
            return REGISTRANDO;
        }
    }
}

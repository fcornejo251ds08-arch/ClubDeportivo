package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import com.club.deportivo.data.DbContract.InscripcionEquipoT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.model.InscripcionEquipo;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla inscripcion_equipo.
 */
public class InscripcionEquipoDao {

    private final DbHelper helper;

    public InscripcionEquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public boolean estaInscrito(long idCampeonato, long idEquipo) {
        String sql = "SELECT 1 FROM inscripcion_equipo WHERE id_campeonato = ? AND id_equipo = ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)})) {
            return c.moveToFirst();
        }
    }

    public void inscribir(long idCampeonato, long idEquipo, long registradoPor) {
        if (estaInscrito(idCampeonato, idEquipo)) {
            throw new IllegalArgumentException("El equipo ya se encuentra inscrito en este campeonato.");
        }
        ContentValues v = new ContentValues();
        v.put(InscripcionEquipoT.ID_CAMPEONATO, idCampeonato);
        v.put(InscripcionEquipoT.ID_EQUIPO, idEquipo);
        v.put(InscripcionEquipoT.REGISTRADO_POR, registradoPor);
        helper.getWritableDatabase().insertOrThrow(InscripcionEquipoT.TABLA, null, v);
    }

    public void desinscribir(long idCampeonato, long idEquipo) {
        helper.getWritableDatabase().delete(
                InscripcionEquipoT.TABLA,
                InscripcionEquipoT.ID_CAMPEONATO + " = ? AND " + InscripcionEquipoT.ID_EQUIPO + " = ?",
                new String[]{String.valueOf(idCampeonato), String.valueOf(idEquipo)}
        );
    }

    public List<Equipo> listarEquiposPorCampeonato(long idCampeonato) {
        String sql = "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre, i.fecha_inscripcion " +
                "FROM inscripcion_equipo i " +
                "JOIN equipo e ON e.id_equipo = i.id_equipo " +
                "LEFT JOIN persona p ON p.dni = e.dni_delegado " +
                "WHERE i.id_campeonato = ? " +
                "ORDER BY e.nombre COLLATE NOCASE";

        List<Equipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idCampeonato)})) {
            int iId = c.getColumnIndexOrThrow("id_equipo");
            int iDni = c.getColumnIndexOrThrow("dni_delegado");
            int iNombre = c.getColumnIndexOrThrow("nombre");
            int iLogo = c.getColumnIndexOrThrow("logotipo_url");
            int iEstado = c.getColumnIndexOrThrow("estado");
            int iDelNombre = c.getColumnIndexOrThrow("delegado_nombre");

            while (c.moveToNext()) {
                Equipo e = new Equipo();
                e.idEquipo = c.getLong(iId);
                e.dniDelegado = c.getString(iDni);
                e.nombre = c.getString(iNombre);
                e.logotipoUrl = c.getString(iLogo);
                e.estado = EstadoEquipo.desdeBd(c.getString(iEstado));
                e.delegadoNombre = c.getString(iDelNombre);
                lista.add(e);
            }
        }
        return lista;
    }

    public List<InscripcionEquipo> listarInscripcionesPorEquipo(long idEquipo) {
        String sql = "SELECT i.*, c.denominacion AS campeonato_denominacion, e.nombre AS equipo_nombre " +
                "FROM inscripcion_equipo i " +
                "JOIN campeonato c ON c.id_campeonato = i.id_campeonato " +
                "JOIN equipo e ON e.id_equipo = i.id_equipo " +
                "WHERE i.id_equipo = ? " +
                "ORDER BY c.anio DESC";

        List<InscripcionEquipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(idEquipo)})) {
            int iCamp = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_CAMPEONATO);
            int iEq = c.getColumnIndexOrThrow(InscripcionEquipoT.ID_EQUIPO);
            int iFecha = c.getColumnIndexOrThrow(InscripcionEquipoT.FECHA_INSCRIPCION);
            int iReg = c.getColumnIndexOrThrow(InscripcionEquipoT.REGISTRADO_POR);
            int iCampDenom = c.getColumnIndexOrThrow("campeonato_denominacion");
            int iEqNom = c.getColumnIndexOrThrow("equipo_nombre");

            while (c.moveToNext()) {
                InscripcionEquipo ins = new InscripcionEquipo();
                ins.idCampeonato = c.getLong(iCamp);
                ins.idEquipo = c.getLong(iEq);
                ins.fechaInscripcion = c.getString(iFecha);
                ins.registradoPor = c.getLong(iReg);
                ins.campeonatoDenominacion = c.getString(iCampDenom);
                ins.equipoNombre = c.getString(iEqNom);
                lista.add(ins);
            }
        }
        return lista;
    }
}

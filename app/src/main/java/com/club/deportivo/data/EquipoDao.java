package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.EquipoT;
import com.club.deportivo.data.DbContract.PersonaT;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoEquipo;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla equipo.
 */
public class EquipoDao {

    private static final String SELECT_BASE =
            "SELECT e.*, (p.nombre || ' ' || p.apellidos) AS delegado_nombre " +
            "FROM equipo e LEFT JOIN persona p ON p.dni = e.dni_delegado ";

    private final DbHelper helper;

    public EquipoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Equipo> listar() {
        String sql = SELECT_BASE + "ORDER BY e.nombre COLLATE NOCASE";
        List<Equipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            int iId = c.getColumnIndexOrThrow(EquipoT.ID_EQUIPO);
            int iDni = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
            int iNombre = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
            int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
            int iEstado = c.getColumnIndexOrThrow(EquipoT.ESTADO);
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

    @Nullable
    public Equipo obtener(long id) {
        String sql = SELECT_BASE + "WHERE e.id_equipo = ?";
        List<Equipo> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            int iId = c.getColumnIndexOrThrow(EquipoT.ID_EQUIPO);
            int iDni = c.getColumnIndexOrThrow(EquipoT.DNI_DELEGADO);
            int iNombre = c.getColumnIndexOrThrow(EquipoT.NOMBRE);
            int iLogo = c.getColumnIndexOrThrow(EquipoT.LOGOTIPO_URL);
            int iEstado = c.getColumnIndexOrThrow(EquipoT.ESTADO);
            int iDelNombre = c.getColumnIndexOrThrow("delegado_nombre");

            if (c.moveToFirst()) {
                Equipo e = new Equipo();
                e.idEquipo = c.getLong(iId);
                e.dniDelegado = c.getString(iDni);
                e.nombre = c.getString(iNombre);
                e.logotipoUrl = c.getString(iLogo);
                e.estado = EstadoEquipo.desdeBd(c.getString(iEstado));
                e.delegadoNombre = c.getString(iDelNombre);
                return e;
            }
        }
        return null;
    }

    public boolean existeDelegado(String dniDelegado, long excluirIdEquipo) {
        String sql = "SELECT 1 FROM equipo WHERE dni_delegado = ? AND id_equipo <> ? LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{dniDelegado, String.valueOf(excluirIdEquipo)})) {
            return c.moveToFirst();
        }
    }

    public boolean esDelegadoValido(String dniDelegado) {
        String sql = "SELECT 1 FROM persona WHERE dni = ? AND es_delegado = 1 AND activo = 1 LIMIT 1";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{dniDelegado})) {
            return c.moveToFirst();
        }
    }

    public long insertar(Equipo equipo) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, equipo.dniDelegado);
        v.put(EquipoT.NOMBRE, equipo.nombre);
        v.put(EquipoT.LOGOTIPO_URL, equipo.logotipoUrl);
        v.put(EquipoT.ESTADO, equipo.estado.name());
        return helper.getWritableDatabase().insertOrThrow(EquipoT.TABLA, null, v);
    }

    public void actualizar(Equipo equipo) {
        ContentValues v = new ContentValues();
        v.put(EquipoT.DNI_DELEGADO, equipo.dniDelegado);
        v.put(EquipoT.NOMBRE, equipo.nombre);
        v.put(EquipoT.LOGOTIPO_URL, equipo.logotipoUrl);
        v.put(EquipoT.ESTADO, equipo.estado.name());
        helper.getWritableDatabase().update(EquipoT.TABLA, v,
                EquipoT.ID_EQUIPO + " = ?", new String[]{String.valueOf(equipo.idEquipo)});
    }
}

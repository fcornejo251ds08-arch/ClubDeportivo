package com.club.deportivo.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;

import androidx.annotation.Nullable;

import com.club.deportivo.data.DbContract.CampeonatoT;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.EstadoCampeonato;

import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla campeonato.
 */
public class CampeonatoDao {

    private final DbHelper helper;

    public CampeonatoDao(Context context) {
        this.helper = DbHelper.get(context);
    }

    public List<Campeonato> listar() {
        String sql = "SELECT * FROM campeonato ORDER BY anio DESC, denominacion COLLATE NOCASE";
        List<Campeonato> lista = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, null)) {
            int iId = c.getColumnIndexOrThrow(CampeonatoT.ID_CAMPEONATO);
            int iDenom = c.getColumnIndexOrThrow(CampeonatoT.DENOMINACION);
            int iTemp = c.getColumnIndexOrThrow(CampeonatoT.TEMPORADA);
            int iAnio = c.getColumnIndexOrThrow(CampeonatoT.ANIO);
            int iInicio = c.getColumnIndexOrThrow(CampeonatoT.FECHA_INICIO);
            int iFin = c.getColumnIndexOrThrow(CampeonatoT.FECHA_FIN);
            int iVic = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_VICTORIA);
            int iEmp = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_EMPATE);
            int iEst = c.getColumnIndexOrThrow(CampeonatoT.ESTADO);

            while (c.moveToNext()) {
                Campeonato camp = new Campeonato();
                camp.idCampeonato = c.getLong(iId);
                camp.denominacion = c.getString(iDenom);
                camp.temporada = c.getString(iTemp);
                camp.anio = c.getInt(iAnio);
                camp.fechaInicio = c.getString(iInicio);
                camp.fechaFin = c.getString(iFin);
                camp.puntosVictoria = c.getInt(iVic);
                camp.puntosEmpate = c.getInt(iEmp);
                camp.estado = EstadoCampeonato.desdeBd(c.getString(iEst));
                lista.add(camp);
            }
        }
        return lista;
    }

    @Nullable
    public Campeonato obtener(long id) {
        String sql = "SELECT * FROM campeonato WHERE id_campeonato = ?";
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(id)})) {
            int iId = c.getColumnIndexOrThrow(CampeonatoT.ID_CAMPEONATO);
            int iDenom = c.getColumnIndexOrThrow(CampeonatoT.DENOMINACION);
            int iTemp = c.getColumnIndexOrThrow(CampeonatoT.TEMPORADA);
            int iAnio = c.getColumnIndexOrThrow(CampeonatoT.ANIO);
            int iInicio = c.getColumnIndexOrThrow(CampeonatoT.FECHA_INICIO);
            int iFin = c.getColumnIndexOrThrow(CampeonatoT.FECHA_FIN);
            int iVic = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_VICTORIA);
            int iEmp = c.getColumnIndexOrThrow(CampeonatoT.PUNTOS_EMPATE);
            int iEst = c.getColumnIndexOrThrow(CampeonatoT.ESTADO);

            if (c.moveToFirst()) {
                Campeonato camp = new Campeonato();
                camp.idCampeonato = c.getLong(iId);
                camp.denominacion = c.getString(iDenom);
                camp.temporada = c.getString(iTemp);
                camp.anio = c.getInt(iAnio);
                camp.fechaInicio = c.getString(iInicio);
                camp.fechaFin = c.getString(iFin);
                camp.puntosVictoria = c.getInt(iVic);
                camp.puntosEmpate = c.getInt(iEmp);
                camp.estado = EstadoCampeonato.desdeBd(c.getString(iEst));
                return camp;
            }
        }
        return null;
    }

    public long insertar(Campeonato camp) {
        ContentValues v = new ContentValues();
        v.put(CampeonatoT.DENOMINACION, camp.denominacion);
        v.put(CampeonatoT.TEMPORADA, camp.temporada);
        v.put(CampeonatoT.ANIO, camp.anio);
        v.put(CampeonatoT.FECHA_INICIO, camp.fechaInicio);
        v.put(CampeonatoT.FECHA_FIN, camp.fechaFin);
        v.put(CampeonatoT.PUNTOS_VICTORIA, camp.puntosVictoria > 0 ? camp.puntosVictoria : 3);
        v.put(CampeonatoT.PUNTOS_EMPATE, camp.puntosEmpate >= 0 ? camp.puntosEmpate : 1);
        v.put(CampeonatoT.ESTADO, camp.estado.name());
        return helper.getWritableDatabase().insertOrThrow(CampeonatoT.TABLA, null, v);
    }
}

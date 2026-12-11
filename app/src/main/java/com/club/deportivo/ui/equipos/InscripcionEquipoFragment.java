package com.club.deportivo.ui.equipos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.data.EquipoDao;
import com.club.deportivo.data.InscripcionEquipoDao;
import com.club.deportivo.databinding.FragmentInscripcionEquipoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.EstadoCampeonato;
import com.club.deportivo.model.EstadoEquipo;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;

import java.time.LocalDate;

/**
 * Pantalla de gestión y registro de equipos e inscripción en torneos.
 */
public class InscripcionEquipoFragment extends Fragment {

    private FragmentInscripcionEquipoBinding b;
    private EquipoDao equipoDao;
    private CampeonatoDao campeonatoDao;
    private InscripcionEquipoDao inscripcionEquipoDao;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        b = FragmentInscripcionEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        equipoDao = new EquipoDao(requireContext());
        campeonatoDao = new CampeonatoDao(requireContext());
        inscripcionEquipoDao = new InscripcionEquipoDao(requireContext());
        sessionManager = new SessionManager(requireContext());

        b.btnRegistrarEquipo.setOnClickListener(v -> registrarEquipo());
        b.btnCrearCampeonatoEInscribir.setOnClickListener(v -> crearTorneoEInscribir());
    }

    private void registrarEquipo() {
        String nombre = b.etNombreEquipo.getText() != null ? b.etNombreEquipo.getText().toString().trim() : "";
        String dni = b.etDniDelegado.getText() != null ? b.etDniDelegado.getText().toString().trim() : "";

        if (nombre.isEmpty()) {
            b.etNombreEquipo.setError("Ingrese el nombre del equipo");
            return;
        }
        if (dni.length() != 8) {
            b.etDniDelegado.setError("El DNI debe tener 8 dígitos");
            return;
        }

        AppExecutors.ejecutar(this, () -> {
            if (!equipoDao.esDelegadoValido(dni)) {
                throw new IllegalStateException("El DNI ingresado no corresponde a un delegado activo.");
            }
            if (equipoDao.existeDelegado(dni, 0)) {
                throw new IllegalStateException("Este delegado ya se encuentra asignado a otro equipo.");
            }

            Equipo e = new Equipo();
            e.nombre = nombre;
            e.dniDelegado = dni;
            e.estado = EstadoEquipo.ACTIVO;
            return equipoDao.insertar(e);
        }, id -> {
            Toast.makeText(requireContext(), "Equipo registrado exitosamente (ID: " + id + ")", Toast.LENGTH_SHORT).show();
            b.etNombreEquipo.setText("");
            b.etDniDelegado.setText("");
        }, e -> Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void crearTorneoEInscribir() {
        String denominacion = b.etDenominacionCampeonato.getText() != null ? b.etDenominacionCampeonato.getText().toString().trim() : "";
        String tempInput = b.etTemporada.getText() != null ? b.etTemporada.getText().toString().trim() : "";
        String anioStr = b.etAnio.getText() != null ? b.etAnio.getText().toString().trim() : "";

        if (denominacion.isEmpty()) {
            b.etDenominacionCampeonato.setError("Ingrese la denominación del torneo");
            return;
        }
        final String temporadaFinal = tempInput.isEmpty() ? "2026" : tempInput;
        final int anioFinal = anioStr.isEmpty() ? LocalDate.now().getYear() : Integer.parseInt(anioStr);
        final long usuarioId = sessionManager.getUsuarioId();
        final String denomFinal = denominacion;

        AppExecutors.ejecutar(this, () -> {
            Campeonato c = new Campeonato();
            c.denominacion = denomFinal;
            c.temporada = temporadaFinal;
            c.anio = anioFinal;
            c.fechaInicio = LocalDate.now().toString();
            c.fechaFin = LocalDate.now().plusMonths(3).toString();
            c.puntosVictoria = 3;
            c.puntosEmpate = 1;
            c.estado = EstadoCampeonato.REGISTRANDO;

            long idCamp = campeonatoDao.insertar(c);

            var equipos = equipoDao.listar();
            if (!equipos.isEmpty()) {
                long idEquipo = equipos.get(0).idEquipo;
                if (!inscripcionEquipoDao.estaInscrito(idCamp, idEquipo)) {
                    inscripcionEquipoDao.inscribir(idCamp, idEquipo, usuarioId);
                }
            }
            return idCamp;
        }, id -> {
            Toast.makeText(requireContext(), "Torneo creado e inscrito exitosamente (ID: " + id + ")", Toast.LENGTH_SHORT).show();
            b.etDenominacionCampeonato.setText("");
            b.etTemporada.setText("");
            b.etAnio.setText("");
        }, e -> Toast.makeText(requireContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

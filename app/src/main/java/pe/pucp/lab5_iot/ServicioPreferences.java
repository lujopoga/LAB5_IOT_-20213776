package pe.pucp.lab5_iot;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class ServicioPreferences {

    private static final String PREFS_NAME = "ServiciosPrefs";
    private static final String KEY_SERVICIOS = "listaServicios";
    private static final String KEY_HISTORIAL = "historialPagos";

    private SharedPreferences preferences;
    private Gson gson;

    public ServicioPreferences(Context context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }


    public void guardarServicios(List<Servicio> listaServicios) {
        String json = gson.toJson(listaServicios);
        preferences.edit().putString(KEY_SERVICIOS, json).apply();
    }

    public List<Servicio> cargarServicios() {
        String json = preferences.getString(KEY_SERVICIOS, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<Servicio>>(){}.getType();
        return gson.fromJson(json, type);
    }

    public void agregarServicio(Servicio servicio) {
        List<Servicio> lista = cargarServicios();
        lista.add(servicio);
        guardarServicios(lista);
    }

    public void actualizarServicio(Servicio servicioActualizado) {
        List<Servicio> lista = cargarServicios();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getId().equals(servicioActualizado.getId())) {
                lista.set(i, servicioActualizado);
                break;
            }
        }
        guardarServicios(lista);
    }

    public void eliminarServicio(String servicioId) {
        List<Servicio> lista = cargarServicios();
        lista.removeIf(s -> s.getId().equals(servicioId));
        guardarServicios(lista);
    }

    public Servicio buscarServicioPorId(String servicioId) {
        List<Servicio> lista = cargarServicios();
        for (Servicio s : lista) {
            if (s.getId().equals(servicioId)) {
                return s;
            }
        }
        return null;
    }


    public void guardarHistorial(List<PagoHistorial> historial) {
        String json = gson.toJson(historial);
        preferences.edit().putString(KEY_HISTORIAL, json).apply();
    }


    public List<PagoHistorial> cargarHistorial() {
        String json = preferences.getString(KEY_HISTORIAL, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<List<PagoHistorial>>(){}.getType();
        return gson.fromJson(json, type);
    }

    public void agregarPagoHistorial(PagoHistorial pago) {
        List<PagoHistorial> historial = cargarHistorial();
        historial.add(pago);
        guardarHistorial(historial);
    }

    public void limpiarTodo() {
        preferences.edit().clear().apply();
    }
}
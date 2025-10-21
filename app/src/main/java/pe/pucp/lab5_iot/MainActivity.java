package pe.pucp.lab5_iot;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;


public class MainActivity extends AppCompatActivity implements ServicioAdapter.OnServicioListener {

    private static final int PERMISSION_REQUEST_CODE = 123;
    private RecyclerView recyclerViewServicios;
    private TextView textViewMensaje;
    private Button buttonAgregarServicio;
    private Button buttonVerHistorial;
    private ServicioAdapter adapter;
    private List<Servicio> listaServicios;

    private NotificacionHelper notificacionHelper;
    private ServicioPreferences servicioPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        recyclerViewServicios = findViewById(R.id.recyclerViewServicios);
        textViewMensaje = findViewById(R.id.textViewMensaje);
        buttonAgregarServicio = findViewById(R.id.buttonAgregarServicio);
        buttonVerHistorial = findViewById(R.id.buttonVerHistorial);

        listaServicios = new ArrayList<>();

        servicioPreferences = new ServicioPreferences(this);

        notificacionHelper = new NotificacionHelper(this);

        adapter = new ServicioAdapter(listaServicios, this);
        recyclerViewServicios.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewServicios.setAdapter(adapter);


        cargarServicios();


        buttonAgregarServicio.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, FormularioServicioActivity.class);
            startActivity(intent);
        });

        buttonVerHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistorialActivity.class);
            startActivity(intent);
        });

        solicitarPermisoNotificaciones();

        actualizarVista();
    }


    private void cargarServicios() {
        listaServicios.clear();
        listaServicios.addAll(servicioPreferences.cargarServicios());
    }


    private void actualizarVista() {
        if (listaServicios.isEmpty()) {
            textViewMensaje.setVisibility(View.VISIBLE);
            recyclerViewServicios.setVisibility(View.GONE);
        } else {
            textViewMensaje.setVisibility(View.GONE);
            recyclerViewServicios.setVisibility(View.VISIBLE);
        }
    }


    @Override
    public void onPagarClick(int position) {
        Servicio servicio = listaServicios.get(position);


        new android.app.AlertDialog.Builder(this)
                .setTitle("Confirmar Pago")
                .setMessage("¿Marcar como pagado el servicio " + servicio.getNombre() +
                        " (S/ " + String.format("%.2f", servicio.getMonto()) + ")?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    procesarPago(servicio, position);
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void procesarPago(Servicio servicio, int position) {
        long fechaActual = System.currentTimeMillis();
        long diferencia = servicio.getFechaVencimiento() - fechaActual;
        int diasAnticipacion = (int) (diferencia / (24 * 60 * 60 * 1000));

        PagoHistorial pago = new PagoHistorial(
                servicio.getNombre(),
                servicio.getMonto(),
                diasAnticipacion,
                fechaActual
        );
        servicioPreferences.agregarPagoHistorial(pago);

        if (servicio.getPeriodicidad().equalsIgnoreCase("una_vez")) {
            notificacionHelper.cancelarNotificacion(servicio.getId());
            servicioPreferences.eliminarServicio(servicio.getId());
            listaServicios.remove(position);
            adapter.notifyItemRemoved(position);
            actualizarVista();

            Toast.makeText(this, "Pago registrado. Servicio eliminado (pago único)",
                    Toast.LENGTH_LONG).show();
            return;
        }

        notificacionHelper.cancelarNotificacion(servicio.getId());

        long proximaFecha = calcularProximaFecha(servicio.getFechaVencimiento(),
                servicio.getPeriodicidad());

        servicio.setFechaVencimiento(proximaFecha);
        servicioPreferences.actualizarServicio(servicio);

        notificacionHelper.programarNotificacion(servicio);

        adapter.notifyItemChanged(position);

        Toast.makeText(this, "Pago registrado. Próximo vencimiento actualizado",
                Toast.LENGTH_LONG).show();
    }

    private long calcularProximaFecha(long fechaActual, String periodicidad) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.setTimeInMillis(fechaActual);

        switch (periodicidad.toLowerCase()) {
            case "mensual":
                calendar.add(java.util.Calendar.MONTH, 1);
                break;
            case "bimestral":
                calendar.add(java.util.Calendar.MONTH, 2);
                break;
            case "trimestral":
                calendar.add(java.util.Calendar.MONTH, 3);
                break;
            case "anual":
                calendar.add(java.util.Calendar.YEAR, 1);
                break;
            case "una_vez":
            default:

                return fechaActual;
        }

        return calendar.getTimeInMillis();
    }

    @Override
    public void onEditarClick(int position) {
        Servicio servicio = listaServicios.get(position);

        Intent intent = new Intent(MainActivity.this, FormularioServicioActivity.class);
        intent.putExtra("ES_EDICION", true);
        intent.putExtra("SERVICIO_ID", servicio.getId());
        intent.putExtra("SERVICIO_NOMBRE", servicio.getNombre());
        intent.putExtra("SERVICIO_MONTO", servicio.getMonto());
        intent.putExtra("SERVICIO_FECHA", servicio.getFechaVencimiento());
        intent.putExtra("SERVICIO_PERIODICIDAD", servicio.getPeriodicidad());
        intent.putExtra("SERVICIO_IMPORTANCIA", servicio.getImportancia());

        startActivity(intent);
    }

    @Override
    public void onBorrarClick(int position) {
        Servicio servicio = listaServicios.get(position);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Eliminar servicio")
                .setMessage("¿Está seguro de eliminar " + servicio.getNombre() + "?")
                .setPositiveButton("Sí", (dialog, which) -> {

                    notificacionHelper.cancelarNotificacion(servicio.getId());

                    servicioPreferences.eliminarServicio(servicio.getId());


                    listaServicios.remove(position);
                    adapter.notifyItemRemoved(position);


                    actualizarVista();

                    Toast.makeText(this, "Servicio eliminado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("No", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        cargarServicios();
        adapter.notifyDataSetChanged();
        actualizarVista();
    }

    private void solicitarPermisoNotificaciones() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        PERMISSION_REQUEST_CODE);
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == R.id.menu_historial) {
            Intent intent = new Intent(MainActivity.this, HistorialActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

}
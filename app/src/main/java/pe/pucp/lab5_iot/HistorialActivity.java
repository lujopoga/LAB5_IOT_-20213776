package pe.pucp.lab5_iot;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class HistorialActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHistorial;
    private TextView textViewMensajeHistorial;
    private HistorialAdapter adapter;
    private List<PagoHistorial> listaHistorial;
    private ServicioPreferences servicioPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);


        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Historial de Pagos");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }


        recyclerViewHistorial = findViewById(R.id.recyclerViewHistorial);
        textViewMensajeHistorial = findViewById(R.id.textViewMensajeHistorial);


        servicioPreferences = new ServicioPreferences(this);


        listaHistorial = new ArrayList<>();
        listaHistorial.addAll(servicioPreferences.cargarHistorial());


        adapter = new HistorialAdapter(listaHistorial);
        recyclerViewHistorial.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewHistorial.setAdapter(adapter);


        actualizarVista();
    }

    private void actualizarVista() {
        if (listaHistorial.isEmpty()) {
            textViewMensajeHistorial.setVisibility(View.VISIBLE);
            recyclerViewHistorial.setVisibility(View.GONE);
        } else {
            textViewMensajeHistorial.setVisibility(View.GONE);
            recyclerViewHistorial.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
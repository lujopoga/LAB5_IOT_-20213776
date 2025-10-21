package pe.pucp.lab5_iot;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class FormularioServicioActivity extends AppCompatActivity {

    private EditText editTextNombre, editTextMonto;
    private Button buttonSeleccionarFecha, buttonGuardar, buttonCancelar;
    private TextView textViewFechaSeleccionada;
    private Spinner spinnerPeriodicidad, spinnerImportancia;

    private long fechaVencimientoSeleccionada = 0;
    private boolean esEdicion = false;
    private String servicioId = null;
    private ServicioPreferences servicioPreferences;
    private NotificacionHelper notificacionHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario_servicio);


        editTextNombre = findViewById(R.id.editTextNombre);
        editTextMonto = findViewById(R.id.editTextMonto);
        buttonSeleccionarFecha = findViewById(R.id.buttonSeleccionarFecha);
        textViewFechaSeleccionada = findViewById(R.id.textViewFechaSeleccionada);
        spinnerPeriodicidad = findViewById(R.id.spinnerPeriodicidad);
        spinnerImportancia = findViewById(R.id.spinnerImportancia);
        buttonGuardar = findViewById(R.id.buttonGuardar);
        buttonCancelar = findViewById(R.id.buttonCancelar);
        servicioPreferences = new ServicioPreferences(this);
        notificacionHelper = new NotificacionHelper(this);

        configurarSpinners();


        buttonSeleccionarFecha.setOnClickListener(v -> mostrarDatePicker());


        buttonGuardar.setOnClickListener(v -> guardarServicio());


        buttonCancelar.setOnClickListener(v -> finish());

        verificarModoEdicion();
    }

    private void configurarSpinners() {

        ArrayAdapter<CharSequence> adapterPeriodicidad = ArrayAdapter.createFromResource(
                this,
                R.array.periodicidad_array,
                android.R.layout.simple_spinner_item
        );
        adapterPeriodicidad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriodicidad.setAdapter(adapterPeriodicidad);


        ArrayAdapter<CharSequence> adapterImportancia = ArrayAdapter.createFromResource(
                this,
                R.array.importancia_array,
                android.R.layout.simple_spinner_item
        );
        adapterImportancia.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerImportancia.setAdapter(adapterImportancia);
    }

    private void mostrarDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar fechaSeleccionada = Calendar.getInstance();
                    fechaSeleccionada.set(year, month, dayOfMonth);
                    fechaVencimientoSeleccionada = fechaSeleccionada.getTimeInMillis();

                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                    textViewFechaSeleccionada.setText("Fecha seleccionada: " +
                            sdf.format(fechaSeleccionada.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.show();
    }

    private void guardarServicio() {

        String nombre = editTextNombre.getText().toString().trim();
        String montoStr = editTextMonto.getText().toString().trim();

        if (nombre.isEmpty()) {
            Toast.makeText(this, "Ingrese el nombre del servicio", Toast.LENGTH_SHORT).show();
            return;
        }

        if (montoStr.isEmpty()) {
            Toast.makeText(this, "Ingrese el monto", Toast.LENGTH_SHORT).show();
            return;
        }

        if (fechaVencimientoSeleccionada == 0) {
            Toast.makeText(this, "Seleccione una fecha de vencimiento", Toast.LENGTH_SHORT).show();
            return;
        }

        double monto = Double.parseDouble(montoStr);
        String periodicidad = spinnerPeriodicidad.getSelectedItem().toString().toLowerCase().replace(" ", "_");
        String importancia = spinnerImportancia.getSelectedItem().toString().toLowerCase();

        String id = esEdicion ? servicioId : UUID.randomUUID().toString();
        Servicio nuevoServicio = new Servicio(id, nombre, monto, fechaVencimientoSeleccionada,
                periodicidad, importancia);

        if (esEdicion) {

            notificacionHelper.cancelarNotificacion(nuevoServicio.getId());

            servicioPreferences.actualizarServicio(nuevoServicio);
            Toast.makeText(this, "Servicio actualizado", Toast.LENGTH_SHORT).show();
        } else {
            servicioPreferences.agregarServicio(nuevoServicio);
            Toast.makeText(this, "Servicio guardado", Toast.LENGTH_SHORT).show();
        }

        notificacionHelper.programarNotificacion(nuevoServicio);

        finish();

    }

    private void verificarModoEdicion() {
        Intent intent = getIntent();
        esEdicion = intent.getBooleanExtra("ES_EDICION", false);

        if (esEdicion) {

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Editar Servicio");
            }

            servicioId = intent.getStringExtra("SERVICIO_ID");
            String nombre = intent.getStringExtra("SERVICIO_NOMBRE");
            double monto = intent.getDoubleExtra("SERVICIO_MONTO", 0);
            fechaVencimientoSeleccionada = intent.getLongExtra("SERVICIO_FECHA", 0);
            String periodicidad = intent.getStringExtra("SERVICIO_PERIODICIDAD");
            String importancia = intent.getStringExtra("SERVICIO_IMPORTANCIA");


            editTextNombre.setText(nombre);
            editTextMonto.setText(String.valueOf(monto));


            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            textViewFechaSeleccionada.setText("Fecha seleccionada: " +
                    sdf.format(new Date(fechaVencimientoSeleccionada)));


            String[] periodicidadArray = getResources().getStringArray(R.array.periodicidad_array);
            for (int i = 0; i < periodicidadArray.length; i++) {
                if (periodicidadArray[i].toLowerCase().replace(" ", "_").equals(periodicidad)) {
                    spinnerPeriodicidad.setSelection(i);
                    break;
                }
            }


            String[] importanciaArray = getResources().getStringArray(R.array.importancia_array);
            for (int i = 0; i < importanciaArray.length; i++) {
                if (importanciaArray[i].toLowerCase().equals(importancia)) {
                    spinnerImportancia.setSelection(i);
                    break;
                }
            }


            buttonGuardar.setText("Actualizar Servicio");
        }
    }

}
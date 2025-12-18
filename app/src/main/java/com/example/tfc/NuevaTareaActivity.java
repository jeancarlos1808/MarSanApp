package com.example.tfc;


import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import android.widget.AdapterView;

public class NuevaTareaActivity extends AppCompatActivity {

    private Button btnAtras, btnCrear, btnBorrar;
    private Spinner spinnerClientes;
    private EditText etNombreTarea, etInformacionTarea;
    private TextView tvTitulo;

    private String usuarioActual = "";
    private int totalClientes = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nueva_tarea);

        Intent intent = getIntent();
        if (intent != null) {
            totalClientes = intent.getIntExtra("TOTAL_CLIENTES", 10);
            usuarioActual = intent.getStringExtra("USUARIO");
        }

        inicializarVistas();

        configurarSpinnerClientes();

        configurarBotones();

        if (usuarioActual != null && !usuarioActual.isEmpty()) {
            tvTitulo.setText("m o r s o n - " + usuarioActual);
        }
    }

    private void inicializarVistas() {
        btnAtras = findViewById(R.id.btnAtras);
        btnCrear = findViewById(R.id.btnCrear);
        btnBorrar = findViewById(R.id.btnBorrar);
        spinnerClientes = findViewById(R.id.spinnerClientes);
        etNombreTarea = findViewById(R.id.etNombreTarea);
        etInformacionTarea = findViewById(R.id.etInformacionTarea);
        tvTitulo = findViewById(R.id.tvTitulo);
    }

    private void configurarSpinnerClientes() {
        // Crear array de clientes (en una app real, esto vendría de la BD)
        String[] clientes = new String[totalClientes];
        for (int i = 0; i < totalClientes; i++) {
            clientes[i] = "Cliente " + (i + 1);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                clientes
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClientes.setAdapter(adapter);

        spinnerClientes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String clienteSeleccionado = (String) parent.getItemAtPosition(position);
                Toast.makeText(NuevaTareaActivity.this,
                        "Cliente seleccionado: " + clienteSeleccionado,
                        Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No hacer nada
            }
        });
    }

    private void configurarBotones() {
        btnAtras.setOnClickListener(v -> {
            regresarPantallaAnterior();
        });

        btnCrear.setOnClickListener(v -> {
            crearNuevaTarea();
        });

        btnBorrar.setOnClickListener(v -> {
            borrarFormulario();
        });
    }

    private void crearNuevaTarea() {
        String clienteSeleccionado = spinnerClientes.getSelectedItem().toString();
        String nombreTarea = etNombreTarea.getText().toString().trim();
        String informacionTarea = etInformacionTarea.getText().toString().trim();

        if (nombreTarea.isEmpty()) {
            etNombreTarea.setError("Ingresa un nombre para la tarea");
            etNombreTarea.requestFocus();
            return;
        }

        if (informacionTarea.isEmpty()) {
            etInformacionTarea.setError("Describe la tarea");
            etInformacionTarea.requestFocus();
            return;
        }

        String resumen = String.format(
                "=== NUEVA TAREA CREADA ===\n\n" +
                        "Cliente: %s\n" +
                        "Tarea: %s\n" +
                        "Información: %s\n\n" +
                        "Creada por: %s\n" +
                        "Fecha: %s",
                clienteSeleccionado,
                nombreTarea,
                informacionTarea,
                usuarioActual,
                java.text.DateFormat.getDateTimeInstance().format(new java.util.Date())
        );

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Confirmar Creación");
        builder.setMessage(resumen);
        builder.setPositiveButton("Confirmar", (dialog, which) -> {
            Toast.makeText(NuevaTareaActivity.this,
                    "¡Tarea creada exitosamente!",
                    Toast.LENGTH_LONG).show();

            finish();
        });
        builder.setNegativeButton("Editar", (dialog, which) -> {
            dialog.dismiss();
        });
        builder.show();
    }

    private void borrarFormulario() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Borrar Formulario");
        builder.setMessage("¿Estás seguro de que quieres borrar todos los datos?");
        builder.setPositiveButton("Sí, borrar", (dialog, which) -> {
            spinnerClientes.setSelection(0);
            etNombreTarea.setText("");
            etInformacionTarea.setText("");
            etNombreTarea.requestFocus();

            Toast.makeText(this, "Formulario borrado", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });
        builder.show();
    }

    private void regresarPantallaAnterior() {
        // Verificar si hay datos sin guardar
        if (hayDatosSinGuardar()) {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Datos sin guardar");
            builder.setMessage("Tienes datos sin guardar. ¿Qué deseas hacer?");
            builder.setPositiveButton("Guardar y salir", (dialog, which) -> {
                crearNuevaTarea();
            });
            builder.setNegativeButton("Descartar y salir", (dialog, which) -> {
                finish();
            });
            builder.setNeutralButton("Cancelar", (dialog, which) -> {
                dialog.dismiss();
            });
            builder.show();
        } else {
            finish();
        }
    }

    private boolean hayDatosSinGuardar() {
        return !etNombreTarea.getText().toString().trim().isEmpty() ||
                !etInformacionTarea.getText().toString().trim().isEmpty();
    }

    @Override
    public void onBackPressed() {
        regresarPantallaAnterior();
    }

    public void mostrarAyuda(View view) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Ayuda - Nueva Tarea");
        builder.setMessage(
                "Instrucciones para crear una nueva tarea:\n\n" +
                        "1. Selecciona un cliente de la lista\n" +
                        "2. Escribe un nombre descriptivo para la tarea\n" +
                        "3. Detalla la información del trabajo\n" +
                        "4. Presiona 'Crear' para guardar la tarea\n\n" +
                        "Opciones:\n" +
                        "• Borrar: Limpia todos los campos\n" +
                        "• Atrás: Regresa a la lista de clientes"
        );
        builder.setPositiveButton("Entendido", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
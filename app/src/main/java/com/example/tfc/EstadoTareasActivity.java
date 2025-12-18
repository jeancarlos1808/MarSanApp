package com.example.tfc;


import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Random;

public class EstadoTareasActivity extends AppCompatActivity {

    private TextView tvPendientes, tvEnProgreso, tvCompletadas, tvTotal;
    private Button btnRefrescar, btnLogout, btnFormulario, btnClientes;
    private TextView titleHeader, subtitleHeader;


    private int pendientes = 12;
    private int enProgreso = 8;
    private int completadas = 24;

    private String usuarioActual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estado_tareas);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("USUARIO")) {
            usuarioActual = intent.getStringExtra("USUARIO");
        }

        inicializarVistas();

        if (usuarioActual != null && !usuarioActual.isEmpty()) {
            subtitleHeader.setText("Bienvenido: " + usuarioActual);
        }

        actualizarEstadisticas();

        configurarBotones();
    }

    private void inicializarVistas() {
        tvPendientes = findViewById(R.id.tvPendientes);
        tvEnProgreso = findViewById(R.id.tvEnProgreso);
        tvCompletadas = findViewById(R.id.tvCompletadas);
        tvTotal = findViewById(R.id.tvTotal);
        btnRefrescar = findViewById(R.id.btnRefrescar);
        btnLogout = findViewById(R.id.btnLogout);
        btnFormulario = findViewById(R.id.btnFormulario);
        btnClientes = findViewById(R.id.btnClientes);
        titleHeader = findViewById(R.id.titleHeader);
        subtitleHeader = findViewById(R.id.subtitleHeader);
    }

    private void configurarBotones() {
        btnRefrescar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refrescarEstadisticas();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cerrarSesion();
            }
        });

        btnFormulario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                irAFormulario();
            }
        });

        btnClientes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                irAClientes();
            }
        });
    }

    private void actualizarEstadisticas() {
        int total = pendientes + enProgreso + completadas;

        tvPendientes.setText(String.valueOf(pendientes));
        tvEnProgreso.setText(String.valueOf(enProgreso));
        tvCompletadas.setText(String.valueOf(completadas));
        tvTotal.setText(String.valueOf(total));
    }

    private void refrescarEstadisticas() {
        Toast.makeText(this, "Actualizando estadísticas...", Toast.LENGTH_SHORT).show();


        Random random = new Random();

        pendientes = 10 + random.nextInt(10);
        enProgreso = 5 + random.nextInt(10);
        completadas = 20 + random.nextInt(15);

        actualizarEstadisticas();

        Toast.makeText(this, "¡Estadísticas actualizadas!", Toast.LENGTH_SHORT).show();
    }

    private void cerrarSesion() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Cerrar Sesión");
        builder.setMessage("¿Estás seguro de que quieres cerrar sesión?");
        builder.setPositiveButton("Sí", (dialog, which) -> {
            Intent intent = new Intent(EstadoTareasActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
        builder.setNegativeButton("No", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void irAFormulario() {
        Intent intent = new Intent(EstadoTareasActivity.this, FormularioActivity.class);
        intent.putExtra("USUARIO", usuarioActual);
        startActivity(intent);
    }

    private void irAClientes() {
        Intent intent = new Intent(EstadoTareasActivity.this, ClientesActivity.class);
        intent.putExtra("USUARIO", usuarioActual);
        startActivity(intent);
    }

    @Override
    public void onBackPressed() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Opciones");
        builder.setMessage("¿Qué deseas hacer?");

        builder.setPositiveButton("Formulario", (dialog, which) -> {
            irAFormulario();
        });

        builder.setNegativeButton("Clientes", (dialog, which) -> {
            irAClientes();
        });

        builder.setNeutralButton("Cerrar Sesión", (dialog, which) -> {
            cerrarSesion();
        });

        builder.setNeutralButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.setNeutralButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.setPositiveButton("Formulario", (dialog, which) -> irAFormulario());
        builder.setNegativeButton("Clientes", (dialog, which) -> irAClientes());

        builder.show();
    }

    public void mostrarAyuda(View view) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Ayuda - Panel de Control");
        builder.setMessage(
                "Esta pantalla muestra el estado actual de todas las tareas:\n\n" +
                        "• Pendientes: Tareas que aún no han comenzado\n" +
                        "• En Progreso: Tareas que están en ejecución\n" +
                        "• Completadas: Tareas finalizadas exitosamente\n" +
                        "• Total: Suma de todas las tareas\n\n" +
                        "Opciones disponibles:\n" +
                        "1. Actualizar Estadísticas: Refresca los datos\n" +
                        "2. Ir a Formulario: Accede al formulario de trabajo\n" +
                        "3. Ver Clientes: Muestra la lista de clientes\n" +
                        "4. Cerrar Sesión: Termina la sesión actual"
        );
        builder.setPositiveButton("Entendido", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    public void mostrarDetallesEstadisticas(View view) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Detalles de Estadísticas");

        int total = pendientes + enProgreso + completadas;
        double porcentajePendientes = total > 0 ? (pendientes * 100.0 / total) : 0;
        double porcentajeEnProgreso = total > 0 ? (enProgreso * 100.0 / total) : 0;
        double porcentajeCompletadas = total > 0 ? (completadas * 100.0 / total) : 0;

        String mensaje = String.format(
                "Resumen detallado:\n\n" +
                        "Tareas Pendientes: %d (%.1f%%)\n" +
                        "Tareas en Progreso: %d (%.1f%%)\n" +
                        "Tareas Completadas: %d (%.1f%%)\n\n" +
                        "Total General: %d tareas\n\n" +
                        "Eficiencia: %.1f%%",
                pendientes, porcentajePendientes,
                enProgreso, porcentajeEnProgreso,
                completadas, porcentajeCompletadas,
                total,
                porcentajeCompletadas
        );

        builder.setMessage(mensaje);
        builder.setPositiveButton("Aceptar", (dialog, which) -> dialog.dismiss());
        builder.setNegativeButton("Actualizar", (dialog, which) -> {
            refrescarEstadisticas();
            dialog.dismiss();
        });
        builder.show();
    }
}
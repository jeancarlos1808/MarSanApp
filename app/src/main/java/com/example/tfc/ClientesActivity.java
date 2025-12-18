package com.example.tfc;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ClientesActivity extends AppCompatActivity implements ClienteAdapter.OnClienteClickListener {

    private RecyclerView rvClientes;
    private ClienteAdapter clienteAdapter;
    private List<Cliente> listaClientes;
    private TextView tvTotalClientes;
    private Button btnAtras, btnAgregarCliente, btnActualizar, btnNuevaTarea;

    private String usuarioActual = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_clientes);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("USUARIO")) {
            usuarioActual = intent.getStringExtra("USUARIO");
        }

        inicializarVistas();

        configurarRecyclerView();

        cargarClientes();

        configurarBotones();
    }

    private void inicializarVistas() {
        rvClientes = findViewById(R.id.rvClientes);
        tvTotalClientes = findViewById(R.id.tvTotalClientes);
        btnAtras = findViewById(R.id.btnAtras);
        btnAgregarCliente = findViewById(R.id.btnAgregarCliente);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnNuevaTarea = findViewById(R.id.btnNuevaTarea);
    }

    private void configurarRecyclerView() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        rvClientes.setLayoutManager(layoutManager);

        listaClientes = new ArrayList<>();
        clienteAdapter = new ClienteAdapter(listaClientes, this);
        rvClientes.setAdapter(clienteAdapter);
    }

    private void cargarClientes() {
        listaClientes.clear();

        Random random = new Random();
        for (int i = 1; i <= 10; i++) {
            String dni = generarDNI(random);
            int pendientes = random.nextInt(10) + 1; // 1-10
            int completadas = random.nextInt(20) + 1; // 1-20

            Cliente cliente = new Cliente(
                    i,
                    "Cliente " + i,
                    dni,
                    pendientes,
                    completadas
            );

            listaClientes.add(cliente);
        }

        clienteAdapter.actualizarLista(listaClientes);

        tvTotalClientes.setText(String.valueOf(listaClientes.size()));
    }

    private String generarDNI(Random random) {
        int numero = 10000000 + random.nextInt(90000000);
        String letras = "TRWAGMYFPDXBNJZSQVHLCKE";
        char letra = letras.charAt(numero % 23);
        return numero + "" + letra;
    }

    private void configurarBotones() {
        btnAtras.setOnClickListener(v -> {
            regresarPantallaAnterior();
        });

        btnNuevaTarea.setOnClickListener(v -> {
            irANuevaTarea();
        });

        btnAgregarCliente.setOnClickListener(v -> {
            agregarNuevoCliente();
        });

        btnActualizar.setOnClickListener(v -> {
            actualizarListaClientes();
        });
    }

    private void irANuevaTarea() {
        Intent intent = new Intent(ClientesActivity.this, NuevaTareaActivity.class);

        intent.putExtra("TOTAL_CLIENTES", listaClientes.size());
        if (usuarioActual != null && !usuarioActual.isEmpty()) {
            intent.putExtra("USUARIO", usuarioActual);
        }

        ArrayList<String> nombresClientes = new ArrayList<>();
        for (Cliente cliente : listaClientes) {
            nombresClientes.add(cliente.getNombre());
        }
        intent.putStringArrayListExtra("NOMBRES_CLIENTES", nombresClientes);

        startActivity(intent);

        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void agregarNuevoCliente() {
        Random random = new Random();
        int nuevoId = listaClientes.size() + 1;
        String dni = generarDNI(random);
        int pendientes = random.nextInt(5) + 1;
        int completadas = random.nextInt(10) + 1;

        Cliente nuevoCliente = new Cliente(
                nuevoId,
                "Cliente " + nuevoId,
                dni,
                pendientes,
                completadas
        );

        listaClientes.add(nuevoCliente);
        clienteAdapter.actualizarLista(listaClientes);

        tvTotalClientes.setText(String.valueOf(listaClientes.size()));

        Toast.makeText(this,
                "Cliente " + nuevoId + " agregado exitosamente",
                Toast.LENGTH_SHORT).show();

        rvClientes.smoothScrollToPosition(listaClientes.size() - 1);
    }

    private void actualizarListaClientes() {
        Toast.makeText(this, "Actualizando lista de clientes...", Toast.LENGTH_SHORT).show();

        Random random = new Random();
        for (Cliente cliente : listaClientes) {
            // Actualizar tareas aleatoriamente
            int cambioPendientes = random.nextInt(3) - 1; // -1, 0, 1
            int cambioCompletadas = random.nextInt(3); // 0, 1, 2

            cliente.setTareasPendientes(
                    Math.max(0, cliente.getTareasPendientes() + cambioPendientes)
            );
            cliente.setTareasCompletadas(
                    cliente.getTareasCompletadas() + cambioCompletadas
            );
        }

        clienteAdapter.actualizarLista(listaClientes);
        Toast.makeText(this, "¡Lista de clientes actualizada!", Toast.LENGTH_SHORT).show();
    }

    private void regresarPantallaAnterior() {
        finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    public void onClienteClick(Cliente cliente) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Detalles del Cliente");
        builder.setMessage(
                "ID: " + cliente.getId() + "\n" +
                        "Nombre: " + cliente.getNombre() + "\n" +
                        "DNI: " + cliente.getDni() + "\n" +
                        "Tareas Pendientes: " + cliente.getTareasPendientes() + "\n" +
                        "Tareas Completadas: " + cliente.getTareasCompletadas() + "\n" +
                        "Total Tareas: " + cliente.getTotalTareas()
        );
        builder.setPositiveButton("Aceptar", (dialog, which) -> dialog.dismiss());
        builder.setNegativeButton("Crear Tarea", (dialog, which) -> {
            crearTareaParaCliente(cliente);
            dialog.dismiss();
        });
        builder.setNeutralButton("Editar", (dialog, which) -> {
            editarCliente(cliente);
            dialog.dismiss();
        });
        builder.show();
    }

    private void crearTareaParaCliente(Cliente cliente) {
        Intent intent = new Intent(this, NuevaTareaActivity.class);
        intent.putExtra("CLIENTE_SELECCIONADO", cliente.getNombre());
        intent.putExtra("CLIENTE_ID", cliente.getId());
        intent.putExtra("TOTAL_CLIENTES", listaClientes.size());
        if (usuarioActual != null && !usuarioActual.isEmpty()) {
            intent.putExtra("USUARIO", usuarioActual);
        }
        startActivity(intent);
    }

    @Override
    public void onVerDetallesClick(Cliente cliente) {
        mostrarTareasCliente(cliente);
    }

    private void mostrarTareasCliente(Cliente cliente) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Tareas de " + cliente.getNombre());

        double porcentajeCompletado = cliente.getTotalTareas() > 0 ?
                (cliente.getTareasCompletadas() * 100.0 / cliente.getTotalTareas()) : 0;

        String contenido = String.format(
                "Cliente: %s\nDNI: %s\n\n" +
                        "=== ESTADO DE TAREAS ===\n\n" +
                        "📋 Tareas Pendientes: %d\n" +
                        "✅ Tareas Completadas: %d\n" +
                        "📊 Total Tareas: %d\n\n" +
                        "📈 Porcentaje completado: %.1f%%\n\n" +
                        "Última actualización: %s",
                cliente.getNombre(),
                cliente.getDni(),
                cliente.getTareasPendientes(),
                cliente.getTareasCompletadas(),
                cliente.getTotalTareas(),
                porcentajeCompletado,
                java.text.DateFormat.getDateTimeInstance().format(new java.util.Date())
        );

        builder.setMessage(contenido);
        builder.setPositiveButton("Aceptar", (dialog, which) -> dialog.dismiss());
        builder.setNegativeButton("Nueva Tarea", (dialog, which) -> {
            crearTareaParaCliente(cliente);
            dialog.dismiss();
        });
        builder.setNeutralButton("Reporte", (dialog, which) -> {
            generarReporteCliente(cliente);
            dialog.dismiss();
        });
        builder.show();
    }

    private void generarReporteCliente(Cliente cliente) {
        Toast.makeText(this,
                "Generando reporte para " + cliente.getNombre() + "...",
                Toast.LENGTH_SHORT).show();

        // Después de un breve delay, mostrar confirmación
        new android.os.Handler().postDelayed(() -> {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Reporte Generado");
            builder.setMessage(
                    "✅ Reporte generado exitosamente\n\n" +
                            "Cliente: " + cliente.getNombre() + "\n" +
                            "Archivo: Reporte_" + cliente.getId() + "_" +
                            cliente.getNombre().replace(" ", "_") + ".pdf\n" +
                            "Guardado en: /Documents/MarSan/Reportes/\n\n" +
                            "¿Qué deseas hacer?"
            );
            builder.setPositiveButton("Abrir", (dialog, which) -> {
                Toast.makeText(this, "Abriendo reporte...", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
            builder.setNegativeButton("Compartir", (dialog, which) -> {
                Toast.makeText(this, "Compartiendo reporte...", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            });
            builder.setNeutralButton("Cerrar", (dialog, which) -> dialog.dismiss());
            builder.show();
        }, 1000);
    }

    private void editarCliente(Cliente cliente) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Editar Cliente: " + cliente.getNombre());
        builder.setMessage("¿Qué deseas editar?");

        builder.setPositiveButton("Cambiar Nombre", (dialog, which) -> {
            cambiarNombreCliente(cliente);
        });

        builder.setNegativeButton("Actualizar Tareas", (dialog, which) -> {
            actualizarTareasCliente(cliente);
        });

        builder.setNeutralButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
        });

        builder.show();
    }

    private void cambiarNombreCliente(Cliente cliente) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Cambiar Nombre del Cliente");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Nuevo nombre");
        input.setText(cliente.getNombre());
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nuevoNombre = input.getText().toString().trim();
            if (!nuevoNombre.isEmpty()) {
                cliente.setNombre(nuevoNombre);
                clienteAdapter.actualizarLista(listaClientes);
                Toast.makeText(this, "Nombre actualizado", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void actualizarTareasCliente(Cliente cliente) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Actualizar Tareas - " + cliente.getNombre());

        View view = getLayoutInflater().inflate(R.layout.dialog_actualizar_tareas, null);
        android.widget.EditText etPendientes = view.findViewById(R.id.etPendientes);
        android.widget.EditText etCompletadas = view.findViewById(R.id.etCompletadas);

        etPendientes.setText(String.valueOf(cliente.getTareasPendientes()));
        etCompletadas.setText(String.valueOf(cliente.getTareasCompletadas()));

        builder.setView(view);

        builder.setPositiveButton("Actualizar", (dialog, which) -> {
            try {
                int nuevasPendientes = Integer.parseInt(etPendientes.getText().toString());
                int nuevasCompletadas = Integer.parseInt(etCompletadas.getText().toString());

                cliente.setTareasPendientes(nuevasPendientes);
                cliente.setTareasCompletadas(nuevasCompletadas);
                clienteAdapter.actualizarLista(listaClientes);

                Toast.makeText(this, "Tareas actualizadas", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Ingresa números válidos", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    @Override
    public void onBackPressed() {
        regresarPantallaAnterior();
    }


    public void mostrarAyuda(View view) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Ayuda - Gestión de Clientes");
        builder.setMessage(
                "📱 GESTIÓN DE CLIENTES\n\n" +
                        "• Cada tarjeta muestra un cliente con información completa\n" +
                        "• Toque en un cliente para ver/editar detalles\n" +
                        "• Botón 'Ver': Muestra el estado de tareas del cliente\n\n" +
                        "🎯 ACCIONES DISPONIBLES:\n\n" +
                        "➕ NUEVA TAREA: Crear tarea para cliente seleccionado\n" +
                        "➕ AGREGAR CLIENTE: Añadir nuevo cliente al sistema\n" +
                        "🔄 ACTUALIZAR: Refrescar información de clientes\n" +
                        "🔙 ATRÁS: Volver al panel principal\n\n" +
                        "📊 TOTAL: Muestra el número de clientes registrados"
        );
        builder.setPositiveButton("Entendido", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
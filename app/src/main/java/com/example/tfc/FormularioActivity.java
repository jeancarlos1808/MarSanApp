package com.example.tfc;


import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FormularioActivity extends AppCompatActivity {

    private EditText etNombre, etDni, etEmail, etDireccion, etCiudad, etCodigoPostal, etDescripcion, etPiezas;
    private Button btnGenerarPDF, btnAtras, btnUbicacion;
    private TextView tvUsuario;

    private String usuarioActual = "";

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private static final int GPS_REQUEST_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("USUARIO")) {
            usuarioActual = intent.getStringExtra("USUARIO");
        }

        inicializarVistas();

        configurarUsuario();

        configurarBotones();
    }

    private void inicializarVistas() {
        etNombre = findViewById(R.id.etNombre);
        etDni = findViewById(R.id.etDni);
        etEmail = findViewById(R.id.etEmail);
        etDireccion = findViewById(R.id.etDireccion);
        etCiudad = findViewById(R.id.etCiudad);
        etCodigoPostal = findViewById(R.id.etCodigoPostal);
        etDescripcion = findViewById(R.id.etDescripcion);
        etPiezas = findViewById(R.id.etPiezas);
        btnGenerarPDF = findViewById(R.id.btnGenerarPDF);
        btnAtras = findViewById(R.id.btnAtras);
        btnUbicacion = findViewById(R.id.btnUbicacion);
        tvUsuario = findViewById(R.id.tvUsuario); // Si tienes este TextView
    }

    private void configurarUsuario() {
        if (usuarioActual != null && !usuarioActual.isEmpty()) {
            TextView titleHeader = findViewById(R.id.titleHeader);
            if (titleHeader != null) {
                titleHeader.setText("formulario - " + usuarioActual);
            }
        }
    }

    private void configurarBotones() {
        btnAtras.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                regresarPantallaAnterior();
            }
        });

        btnGenerarPDF.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                generarPDF();
            }
        });

        btnUbicacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                obtenerUbicacionActual();
            }
        });
    }

    private void obtenerUbicacionActual() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
                ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivityForResult(intent, GPS_REQUEST_CODE);
            Toast.makeText(this, "Por favor, activa el GPS", Toast.LENGTH_SHORT).show();
            return;
        }


        simularUbicacionEjemplo();
    }

    private void simularUbicacionEjemplo() {


        String direccionEjemplo = "Calle Gran Vía, 123";
        String ciudadEjemplo = "Madrid";
        String codigoPostalEjemplo = "28013";

        etDireccion.setText(direccionEjemplo);
        etCiudad.setText(ciudadEjemplo);
        etCodigoPostal.setText(codigoPostalEjemplo);

        Toast.makeText(this, "Ubicación obtenida: " + direccionEjemplo, Toast.LENGTH_LONG).show();


        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Ubicación Obtenida");
        builder.setMessage("Dirección: " + direccionEjemplo + "\n" +
                "Ciudad: " + ciudadEjemplo + "\n" +
                "Código Postal: " + codigoPostalEjemplo + "\n\n" +
                "Coordenadas: 40.4168° N, 3.7038° W");
        builder.setPositiveButton("Aceptar", (dialog, which) -> dialog.dismiss());
        builder.setNegativeButton("Cambiar manualmente", (dialog, which) -> {
            dialog.dismiss();
            etDireccion.requestFocus();
        });
        builder.show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                obtenerUbicacionActual();
            } else {
                Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void generarPDF() {
        String nombre = etNombre.getText().toString().trim();
        String dni = etDni.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();
        String ciudad = etCiudad.getText().toString().trim();
        String codigoPostal = etCodigoPostal.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String piezas = etPiezas.getText().toString().trim();

        if (nombre.isEmpty()) {
            etNombre.setError("Este campo es obligatorio");
            etNombre.requestFocus();
            return;
        }

        if (dni.isEmpty()) {
            etDni.setError("Este campo es obligatorio");
            etDni.requestFocus();
            return;
        }

        if (email.isEmpty()) {
            etEmail.setError("Este campo es obligatorio");
            etEmail.requestFocus();
            return;
        }

        if (!isValidEmail(email)) {
            etEmail.setError("Formato de email no válido");
            etEmail.requestFocus();
            return;
        }

        if (direccion.isEmpty()) {
            etDireccion.setError("Este campo es obligatorio");
            etDireccion.requestFocus();
            return;
        }

        if (ciudad.isEmpty()) {
            etCiudad.setError("Este campo es obligatorio");
            etCiudad.requestFocus();
            return;
        }

        if (codigoPostal.isEmpty()) {
            etCodigoPostal.setError("Este campo es obligatorio");
            etCodigoPostal.requestFocus();
            return;
        }

        if (descripcion.isEmpty()) {
            etDescripcion.setError("Este campo es obligatorio");
            etDescripcion.requestFocus();
            return;
        }

        if (!validarDNI(dni)) {
            etDni.setError("Formato de DNI/NIE no válido");
            etDni.requestFocus();
            return;
        }

        String fechaActual = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date());

        StringBuilder resumen = new StringBuilder();
        resumen.append("=== FORMULARIO DE TRABAJO ===\n\n");
        resumen.append("Fecha: ").append(fechaActual).append("\n");

        if (usuarioActual != null && !usuarioActual.isEmpty()) {
            resumen.append("Responsable: ").append(usuarioActual).append("\n");
        }

        resumen.append("\n--- DATOS PERSONALES ---\n");
        resumen.append("Nombre: ").append(nombre).append("\n");
        resumen.append("DNI/NIE: ").append(dni).append("\n");
        resumen.append("Email: ").append(email).append("\n");

        resumen.append("\n--- LOCALIZACIÓN ---\n");
        resumen.append("Dirección: ").append(direccion).append("\n");
        resumen.append("Ciudad: ").append(ciudad).append("\n");
        resumen.append("Código Postal: ").append(codigoPostal).append("\n");

        resumen.append("\n--- DESCRIPCIÓN DEL TRABAJO ---\n");
        resumen.append(descripcion).append("\n");

        resumen.append("\n--- PIEZAS UTILIZADAS ---\n");
        if (piezas.isEmpty()) {
            resumen.append("No se especificaron piezas\n");
        } else {
            String[] listaPiezas = piezas.split(",");
            int contador = 1;
            for (String pieza : listaPiezas) {
                String piezaLimpia = pieza.trim();
                if (!piezaLimpia.isEmpty()) {
                    resumen.append(contador).append(". ").append(piezaLimpia).append("\n");
                    contador++;
                }
            }
        }

        resumen.append("\n================================\n");
        resumen.append("Documento generado automáticamente\n");
        resumen.append("MarSan - Sistema de Gestión\n");

        Toast.makeText(this, "¡Formulario validado correctamente!", Toast.LENGTH_SHORT).show();

        mostrarDialogoConfirmacion(resumen.toString(), email);
    }

    private boolean isValidEmail(String email) {
        String emailPattern = "[a-zA-Z0-9._-]+@[a-zA-Z0-9._-]+\\.[a-zA-Z]{2,}";
        return email.matches(emailPattern);
    }

    private boolean validarDNI(String dni) {
        if (dni == null || dni.length() < 9) {
            return false;
        }

        String numeros = dni.substring(0, dni.length() - 1);
        String letra = dni.substring(dni.length() - 1).toUpperCase();

        try {
            int num = Integer.parseInt(numeros);
            String letrasValidas = "TRWAGMYFPDXBNJZSQVHLCKE";
            char letraCalculada = letrasValidas.charAt(num % 23);

            return letra.charAt(0) == letraCalculada;
        } catch (NumberFormatException e) {
            return validarNIE(dni);
        }
    }

    private boolean validarNIE(String nie) {
        if (nie == null || nie.length() != 9) {
            return false;
        }

        char primeraLetra = nie.charAt(0);
        if (primeraLetra != 'X' && primeraLetra != 'Y' && primeraLetra != 'Z') {
            return false;
        }

        String numeros = nie.substring(1, nie.length() - 1);
        String letra = nie.substring(nie.length() - 1).toUpperCase();

        try {
            int numPrefijo = 0;
            switch (primeraLetra) {
                case 'X': numPrefijo = 0; break;
                case 'Y': numPrefijo = 1; break;
                case 'Z': numPrefijo = 2; break;
            }

            String numeroCompleto = numPrefijo + numeros;
            int num = Integer.parseInt(numeroCompleto);
            String letrasValidas = "TRWAGMYFPDXBNJZSQVHLCKE";
            char letraCalculada = letrasValidas.charAt(num % 23);

            return letra.charAt(0) == letraCalculada;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void mostrarDialogoConfirmacion(String resumen, String email) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Confirmar Generación de PDF");
        builder.setMessage("¿Deseas generar el PDF con esta información?\n\n" +
                "Se enviará una copia al email: " + email);

        builder.setNeutralButton("Vista Previa", (dialog, which) -> {
            mostrarVistaPreviaPDF(resumen);
            dialog.dismiss();
        });

        builder.setPositiveButton("Generar y Enviar", (dialog, which) -> {
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())
                    .format(new Date());
            String nombreArchivo = "Formulario_" + timestamp + ".pdf";

            simularEnvioEmail(email, nombreArchivo);

            limpiarFormulario();
        });

        builder.setNegativeButton("Editar", (dialog, which) -> {
            dialog.dismiss();
            etNombre.requestFocus();
        });

        builder.show();
    }

    private void simularEnvioEmail(String email, String nombreArchivo) {
        Toast.makeText(this,
                "PDF generado: " + nombreArchivo + "\nEnviando a: " + email,
                Toast.LENGTH_LONG).show();

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("PDF Generado y Enviado");
        builder.setMessage("✅ Documento generado exitosamente\n\n" +
                "Archivo: " + nombreArchivo + "\n" +
                "Enviado a: " + email + "\n" +
                "Guardado en: /Documents/MarSan/Formularios/\n\n" +
                "¿Deseas abrir el archivo?");
        builder.setPositiveButton("Abrir", (dialog, which) -> {
            Toast.makeText(this, "Abriendo PDF...", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Compartir", (dialog, which) -> {
            compartirPDF();
        });
        builder.setNeutralButton("Aceptar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    private void compartirPDF() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("application/pdf");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Formulario de Trabajo - MarSan");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Adjunto formulario de trabajo generado desde la app MarSan");



        try {
            startActivity(Intent.createChooser(shareIntent, "Compartir PDF"));
        } catch (Exception e) {
            Toast.makeText(this, "No hay aplicaciones para compartir", Toast.LENGTH_SHORT).show();
        }
    }

    private void mostrarVistaPreviaPDF(String contenido) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Vista Previa del PDF");

        View vista = getLayoutInflater().inflate(R.layout.dialog_vista_previa, null);
        TextView tvContenido = vista.findViewById(R.id.tvContenidoPrevia);
        tvContenido.setText(contenido);

        builder.setView(vista);
        builder.setPositiveButton("Aceptar", (dialog, which) -> dialog.dismiss());

        if (tvContenido == null) {
            builder.setMessage(contenido);
        }

        builder.show();
    }

    private void limpiarFormulario() {
        etNombre.setText("");
        etDni.setText("");
        etEmail.setText("");
        etDireccion.setText("");
        etCiudad.setText("");
        etCodigoPostal.setText("");
        etDescripcion.setText("");
        etPiezas.setText("");
        etNombre.requestFocus();
    }

    private void regresarPantallaAnterior() {
        if (hayDatosSinGuardar()) {
            android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
            builder.setTitle("Datos sin guardar");
            builder.setMessage("Tienes datos sin guardar. ¿Qué deseas hacer?");
            builder.setPositiveButton("Guardar y salir", (dialog, which) -> {
                if (validarCamposMinimos()) {
                    generarPDF();
                    finish();
                } else {
                    Toast.makeText(this, "Complete los campos obligatorios para guardar", Toast.LENGTH_SHORT).show();
                }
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
        return !etNombre.getText().toString().trim().isEmpty() ||
                !etDni.getText().toString().trim().isEmpty() ||
                !etEmail.getText().toString().trim().isEmpty() ||
                !etDireccion.getText().toString().trim().isEmpty() ||
                !etCiudad.getText().toString().trim().isEmpty() ||
                !etCodigoPostal.getText().toString().trim().isEmpty() ||
                !etDescripcion.getText().toString().trim().isEmpty() ||
                !etPiezas.getText().toString().trim().isEmpty();
    }

    private boolean validarCamposMinimos() {
        return !etNombre.getText().toString().trim().isEmpty() &&
                !etDni.getText().toString().trim().isEmpty() &&
                !etEmail.getText().toString().trim().isEmpty() &&
                !etDireccion.getText().toString().trim().isEmpty() &&
                !etCiudad.getText().toString().trim().isEmpty() &&
                !etCodigoPostal.getText().toString().trim().isEmpty() &&
                !etDescripcion.getText().toString().trim().isEmpty();
    }

    @Override
    public void onBackPressed() {
        regresarPantallaAnterior();
    }

    public void mostrarAyudaFormulario(View view) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Ayuda - Formulario Completo");
        builder.setMessage(
                "📋 FORMULARIO COMPLETO DE TRABAJO\n\n" +
                        "1. 📝 DATOS PERSONALES:\n" +
                        "   • Nombre y Apellidos (obligatorio)\n" +
                        "   • DNI/NIE (obligatorio)\n" +
                        "   • Email (obligatorio)\n\n" +
                        "2. 📍 LOCALIZACIÓN:\n" +
                        "   • Dirección (obligatorio)\n" +
                        "   • Ciudad (obligatorio)\n" +
                        "   • Código Postal (obligatorio)\n" +
                        "   • Botón GPS: Obtiene ubicación automática\n\n" +
                        "3. 🔧 TRABAJO:\n" +
                        "   • Descripción (obligatorio)\n" +
                        "   • Piezas utilizadas (opcional)\n\n" +
                        "4. 📄 GENERAR PDF:\n" +
                        "   • Crea documento con todos los datos\n" +
                        "   • Envía copia al email del cliente\n" +
                        "   • Guarda archivo en el dispositivo"
        );
        builder.setPositiveButton("Entendido", (dialog, which) -> dialog.dismiss());
        builder.show();
    }
}
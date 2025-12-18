package com.example.tfc;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {

    private EditText usuarioEditText;
    private EditText contrasenaEditText;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usuarioEditText = findViewById(R.id.usuarioEditText);
        contrasenaEditText = findViewById(R.id.contrasenaEditText);
        loginButton = findViewById(R.id.loginButton);

        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarSesion();
            }
        });
    }

    private void iniciarSesion() {
        String usuario = usuarioEditText.getText().toString().trim();
        String contrasena = contrasenaEditText.getText().toString().trim();

        if (usuario.isEmpty()) {
            usuarioEditText.setError("Por favor ingresa tu usuario");
            usuarioEditText.requestFocus();
            return;
        }

        if (contrasena.isEmpty()) {
            contrasenaEditText.setError("Por favor ingresa tu contraseña");
            contrasenaEditText.requestFocus();
            return;
        }

        if (usuario.equals("demo") && contrasena.equals("demo123")) {
            Toast.makeText(LoginActivity.this,
                    "Inicio de sesión exitoso",
                    Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(LoginActivity.this, EstadoTareasActivity.class);
            intent.putExtra("USUARIO", usuario); // Pasar el usuario a la siguiente pantalla
            startActivity(intent);
            finish(); // Cerrar la pantalla de login
        } else {
            Toast.makeText(LoginActivity.this,
                    "Usuario o contraseña incorrectos",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }
}
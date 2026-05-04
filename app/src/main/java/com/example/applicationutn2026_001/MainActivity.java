package com.example.applicationutn2026_001;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    EditText txtId, txtNombre, txtLicencia, txtTelefono, txtContrato;
    Button cmdCrear, cmdLeer, cmdActualizar, cmdEliminar, cmdListar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtId = findViewById(R.id.txtId);
        txtNombre = findViewById(R.id.txtNombre);
        txtLicencia = findViewById(R.id.txtLicencia);
        txtTelefono = findViewById(R.id.txtTelefono);
        txtContrato = findViewById(R.id.txtContrato);

        cmdCrear = findViewById(R.id.cmdCrear);
        cmdCrear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                crearConductor();
            }
        });

        cmdLeer = findViewById(R.id.cmdLeer);
        cmdLeer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                leerConductor();
            }
        });

        cmdActualizar = findViewById(R.id.cmdActualizar);
        cmdActualizar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                actualizarConductor();
            }
        });

        cmdEliminar = findViewById(R.id.cmdEliminar);
        cmdEliminar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                eliminarConductor();
            }
        });

        cmdListar = findViewById(R.id.cmdListar);
        cmdListar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ConductoresListActivity.class);
                startActivity(intent);
            }
        });
    }

    private void leerConductor() {
        String idStr = txtId.getText().toString();
        if (idStr.isEmpty()) {
            Toast.makeText(this, "Por favor, ingrese un ID", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            new Thread(() -> {
                try {
                    Conductor conductor = ApiClient.getConductorById(id);
                    runOnUiThread(() -> {
                        if (conductor != null) {
                            txtNombre.setText(conductor.nombreCompleto);
                            txtLicencia.setText(conductor.licenciaConducir);
                            txtTelefono.setText(conductor.telefono);
                            txtContrato.setText(conductor.fechaContratacion);
                            Toast.makeText(MainActivity.this, "Conductor cargado", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(MainActivity.this, "Conductor no encontrado", Toast.LENGTH_SHORT).show();
                        }
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "ID no válido", Toast.LENGTH_SHORT).show();
        }
    }

    private void crearConductor() {
        try {
            Conductor conductor = new Conductor();
            // id_conductor es autoincremental, no se envía
            conductor.nombreCompleto = txtNombre.getText().toString();
            conductor.licenciaConducir = txtLicencia.getText().toString();
            conductor.telefono = txtTelefono.getText().toString();
            conductor.fechaContratacion = txtContrato.getText().toString();

            // Ejecutar en un hilo secundario para no bloquear la UI
            new Thread(() -> {
                try {
                    ApiClient.createConductor(conductor);
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Conductor creado con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();

        } catch (Exception e) {
            Toast.makeText(this, "Error en los datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizarConductor() {
        String idStr = txtId.getText().toString();
        if (idStr.isEmpty()) {
            Toast.makeText(this, "Por favor, ingrese un ID para actualizar", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            Conductor conductor = new Conductor();
            conductor.nombreCompleto = txtNombre.getText().toString();
            conductor.licenciaConducir = txtLicencia.getText().toString();
            conductor.telefono = txtTelefono.getText().toString();
            conductor.fechaContratacion = txtContrato.getText().toString();

            new Thread(() -> {
                try {
                    ApiClient.updateConductor(id, conductor);
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Conductor actualizado con éxito", Toast.LENGTH_SHORT).show();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "ID no válido", Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminarConductor() {
        String idStr = txtId.getText().toString();
        if (idStr.isEmpty()) {
            Toast.makeText(this, "Por favor, ingrese un ID para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int id = Integer.parseInt(idStr);
            new Thread(() -> {
                try {
                    ApiClient.deleteConductor(id);
                    runOnUiThread(() -> {
                        Toast.makeText(MainActivity.this, "Conductor eliminado con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "ID no válido", Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarCampos() {
        txtId.setText("");
        txtNombre.setText("");
        txtLicencia.setText("");
        txtTelefono.setText("");
        txtContrato.setText("");
    }
    
    
}
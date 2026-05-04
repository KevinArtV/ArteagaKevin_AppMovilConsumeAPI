package com.example.applicationutn2026_001;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class ViajesActivity extends AppCompatActivity {

    // Datos del conductor (recibidos por Intent)
    private int idConductor;
    private String nombreConductor;

    // Views
    TextView tvConductorNombre;
    EditText txtIdViaje, txtFecha, txtHoraSalida, txtHoraLlegada;
    Spinner spinnerRuta, spinnerAutobus, spinnerEstado;
    Button cmdCrearViaje, cmdActualizarViaje, cmdEliminarViaje, cmdLimpiarViaje;
    ListView listViewViajes;

    // Datos
    List<ViajeProgramado> viajes = new ArrayList<>();
    List<Ruta> rutas = new ArrayList<>();
    List<Autobus> autobuses = new ArrayList<>();
    ViajeAdapter viajeAdapter;

    // ID del viaje seleccionado para editar/eliminar
    private int idViajeSeleccionado = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_viajes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Recibir datos del conductor
        idConductor = getIntent().getIntExtra("id_conductor", -1);
        nombreConductor = getIntent().getStringExtra("nombre_completo");

        // Inicializar views
        tvConductorNombre = findViewById(R.id.tvConductorNombre);
        txtIdViaje = findViewById(R.id.txtIdViaje);
        txtFecha = findViewById(R.id.txtFecha);
        txtHoraSalida = findViewById(R.id.txtHoraSalida);
        txtHoraLlegada = findViewById(R.id.txtHoraLlegada);
        spinnerRuta = findViewById(R.id.spinnerRuta);
        spinnerAutobus = findViewById(R.id.spinnerAutobus);
        spinnerEstado = findViewById(R.id.spinnerEstado);
        cmdCrearViaje = findViewById(R.id.cmdCrearViaje);
        cmdActualizarViaje = findViewById(R.id.cmdActualizarViaje);
        cmdEliminarViaje = findViewById(R.id.cmdEliminarViaje);
        cmdLimpiarViaje = findViewById(R.id.cmdLimpiarViaje);
        listViewViajes = findViewById(R.id.listViewViajes);

        // Mostrar nombre del conductor
        tvConductorNombre.setText(nombreConductor != null ? nombreConductor : "Conductor");

        // Configurar spinner de estado con valores fijos
        String[] estados = {"Programado", "En curso", "Completado", "Cancelado"};
        ArrayAdapter<String> estadoAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, estados);
        estadoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstado.setAdapter(estadoAdapter);

        // Configurar adapter de viajes
        viajeAdapter = new ViajeAdapter();
        listViewViajes.setAdapter(viajeAdapter);

        // Click en un viaje de la lista → cargar datos en el formulario
        listViewViajes.setOnItemClickListener((parent, view, position, id) -> {
            ViajeProgramado viaje = viajes.get(position);
            cargarViajeEnFormulario(viaje);
        });

        // Botones CRUD
        cmdCrearViaje.setOnClickListener(v -> crearViaje());
        cmdActualizarViaje.setOnClickListener(v -> actualizarViaje());
        cmdEliminarViaje.setOnClickListener(v -> eliminarViaje());
        cmdLimpiarViaje.setOnClickListener(v -> limpiarCampos());

        // Cargar datos iniciales
        cargarSpinners();
        cargarViajes();
    }

    private void cargarSpinners() {
        new Thread(() -> {
            try {
                List<Ruta> listaRutas = ApiClient.getRutas();
                List<Autobus> listaAutobuses = ApiClient.getAutobuses();
                runOnUiThread(() -> {
                    // Rutas
                    rutas.clear();
                    rutas.addAll(listaRutas);
                    ArrayAdapter<Ruta> rutaAdapter = new ArrayAdapter<>(this,
                            android.R.layout.simple_spinner_item, rutas);
                    rutaAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerRuta.setAdapter(rutaAdapter);

                    // Autobuses
                    autobuses.clear();
                    autobuses.addAll(listaAutobuses);
                    ArrayAdapter<Autobus> autobusAdapter = new ArrayAdapter<>(this,
                            android.R.layout.simple_spinner_item, autobuses);
                    autobusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerAutobus.setAdapter(autobusAdapter);
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Error cargando spinners: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void cargarViajes() {
        new Thread(() -> {
            try {
                List<ViajeProgramado> lista = ApiClient.getViajesByConductor(idConductor);
                runOnUiThread(() -> {
                    viajes.clear();
                    viajes.addAll(lista);
                    viajeAdapter.notifyDataSetChanged();
                    if (lista.isEmpty()) {
                        Toast.makeText(this, "No hay viajes programados", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Error al cargar viajes: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void cargarViajeEnFormulario(ViajeProgramado viaje) {
        idViajeSeleccionado = viaje.idViaje;
        txtIdViaje.setText(String.valueOf(viaje.idViaje));
        txtFecha.setText(viaje.fecha != null ? viaje.fecha : "");
        txtHoraSalida.setText(viaje.horaSalida != null ? viaje.horaSalida : "");
        txtHoraLlegada.setText(viaje.horaLlegada != null ? viaje.horaLlegada : "");

        // Seleccionar ruta en el spinner
        for (int i = 0; i < rutas.size(); i++) {
            if (rutas.get(i).idRuta == viaje.idRuta) {
                spinnerRuta.setSelection(i);
                break;
            }
        }

        // Seleccionar autobús en el spinner
        for (int i = 0; i < autobuses.size(); i++) {
            if (autobuses.get(i).idAutobus == viaje.idAutobus) {
                spinnerAutobus.setSelection(i);
                break;
            }
        }

        // Seleccionar estado en el spinner
        String estado = viaje.estadoViaje != null ? viaje.estadoViaje : "Programado";
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinnerEstado.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).equalsIgnoreCase(estado)) {
                spinnerEstado.setSelection(i);
                break;
            }
        }

        Toast.makeText(this, "Viaje #" + viaje.idViaje + " seleccionado", Toast.LENGTH_SHORT).show();
    }

    private void crearViaje() {
        if (rutas.isEmpty() || autobuses.isEmpty()) {
            Toast.makeText(this, "Esperando carga de rutas y autobuses...", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            ViajeProgramado viaje = new ViajeProgramado();
            viaje.idConductor = idConductor;

            Ruta rutaSeleccionada = (Ruta) spinnerRuta.getSelectedItem();
            Autobus autobusSeleccionado = (Autobus) spinnerAutobus.getSelectedItem();

            viaje.idRuta = rutaSeleccionada.idRuta;
            viaje.idAutobus = autobusSeleccionado.idAutobus;
            viaje.fecha = txtFecha.getText().toString();
            viaje.horaSalida = txtHoraSalida.getText().toString();
            viaje.horaLlegada = txtHoraLlegada.getText().toString();
            viaje.estadoViaje = spinnerEstado.getSelectedItem().toString();

            new Thread(() -> {
                try {
                    ApiClient.createViaje(viaje);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Viaje creado con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                        cargarViajes();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this,
                            "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();

        } catch (Exception e) {
            Toast.makeText(this, "Error en los datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void actualizarViaje() {
        if (idViajeSeleccionado == -1) {
            Toast.makeText(this, "Seleccione un viaje de la lista para actualizar", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            ViajeProgramado viaje = new ViajeProgramado();
            viaje.idConductor = idConductor;

            Ruta rutaSeleccionada = (Ruta) spinnerRuta.getSelectedItem();
            Autobus autobusSeleccionado = (Autobus) spinnerAutobus.getSelectedItem();

            viaje.idRuta = rutaSeleccionada.idRuta;
            viaje.idAutobus = autobusSeleccionado.idAutobus;
            viaje.fecha = txtFecha.getText().toString();
            viaje.horaSalida = txtHoraSalida.getText().toString();
            viaje.horaLlegada = txtHoraLlegada.getText().toString();
            viaje.estadoViaje = spinnerEstado.getSelectedItem().toString();

            new Thread(() -> {
                try {
                    ApiClient.updateViaje(idViajeSeleccionado, viaje);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Viaje actualizado con éxito", Toast.LENGTH_SHORT).show();
                        limpiarCampos();
                        cargarViajes();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> Toast.makeText(this,
                            "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                }
            }).start();

        } catch (Exception e) {
            Toast.makeText(this, "Error en los datos: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void eliminarViaje() {
        if (idViajeSeleccionado == -1) {
            Toast.makeText(this, "Seleccione un viaje de la lista para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            try {
                ApiClient.deleteViaje(idViajeSeleccionado);
                runOnUiThread(() -> {
                    Toast.makeText(this, "Viaje eliminado con éxito", Toast.LENGTH_SHORT).show();
                    limpiarCampos();
                    cargarViajes();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void limpiarCampos() {
        idViajeSeleccionado = -1;
        txtIdViaje.setText("");
        txtFecha.setText("");
        txtHoraSalida.setText("");
        txtHoraLlegada.setText("");
        spinnerEstado.setSelection(0);
        if (!rutas.isEmpty()) spinnerRuta.setSelection(0);
        if (!autobuses.isEmpty()) spinnerAutobus.setSelection(0);
    }

    // Adapter personalizado para la lista de viajes
    private class ViajeAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return viajes.size();
        }

        @Override
        public Object getItem(int position) {
            return viajes.get(position);
        }

        @Override
        public long getItemId(int position) {
            return viajes.get(position).idViaje;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ViajesActivity.this)
                        .inflate(R.layout.item_viaje, parent, false);
            }

            ViajeProgramado viaje = viajes.get(position);

            TextView tvId = convertView.findViewById(R.id.tvViajeId);
            TextView tvFecha = convertView.findViewById(R.id.tvViajeFecha);
            TextView tvEstado = convertView.findViewById(R.id.tvViajeEstado);
            TextView tvHorario = convertView.findViewById(R.id.tvViajeHorario);
            TextView tvRutaAutobus = convertView.findViewById(R.id.tvViajeRutaAutobus);

            tvId.setText("ID: " + viaje.idViaje);
            tvFecha.setText(viaje.fecha != null ? viaje.fecha : "Sin fecha");
            tvEstado.setText(viaje.estadoViaje != null ? viaje.estadoViaje : "N/A");

            String salida = viaje.horaSalida != null ? viaje.horaSalida : "--:--";
            String llegada = viaje.horaLlegada != null ? viaje.horaLlegada : "--:--";
            tvHorario.setText("Salida: " + salida + " → Llegada: " + llegada);

            tvRutaAutobus.setText("Ruta: " + viaje.idRuta + " | Autobús: " + viaje.idAutobus);

            return convertView;
        }
    }
}

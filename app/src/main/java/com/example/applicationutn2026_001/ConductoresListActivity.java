package com.example.applicationutn2026_001;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class ConductoresListActivity extends AppCompatActivity {

    ListView listViewConductores;
    List<Conductor> conductores = new ArrayList<>();
    ConductorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_conductores_list);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listViewConductores = findViewById(R.id.listViewConductores);
        adapter = new ConductorAdapter();
        listViewConductores.setAdapter(adapter);

        // Click en un conductor → navegar a ViajesActivity
        listViewConductores.setOnItemClickListener((parent, view, position, id) -> {
            Conductor conductor = conductores.get(position);
            Intent intent = new Intent(ConductoresListActivity.this, ViajesActivity.class);
            intent.putExtra("id_conductor", conductor.idConductor);
            intent.putExtra("nombre_completo", conductor.nombreCompleto);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarConductores();
    }

    private void cargarConductores() {
        new Thread(() -> {
            try {
                List<Conductor> lista = ApiClient.getConductores();
                runOnUiThread(() -> {
                    conductores.clear();
                    conductores.addAll(lista);
                    adapter.notifyDataSetChanged();
                    if (lista.isEmpty()) {
                        Toast.makeText(this, "No hay conductores registrados", Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Error al cargar: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    // Adapter personalizado para la lista de conductores
    private class ConductorAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return conductores.size();
        }

        @Override
        public Object getItem(int position) {
            return conductores.get(position);
        }

        @Override
        public long getItemId(int position) {
            return conductores.get(position).idConductor;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(ConductoresListActivity.this)
                        .inflate(R.layout.item_conductor, parent, false);
            }

            Conductor conductor = conductores.get(position);

            TextView tvNombre = convertView.findViewById(R.id.tvNombreConductor);
            TextView tvLicencia = convertView.findViewById(R.id.tvLicenciaConductor);
            TextView tvTelefono = convertView.findViewById(R.id.tvTelefonoConductor);

            tvNombre.setText(conductor.nombreCompleto);
            tvLicencia.setText("Licencia: " + conductor.licenciaConducir);
            tvTelefono.setText("Tel: " + (conductor.telefono != null ? conductor.telefono : "N/A"));

            return convertView;
        }
    }
}

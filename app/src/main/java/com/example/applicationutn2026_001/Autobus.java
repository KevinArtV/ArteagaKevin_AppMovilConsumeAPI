package com.example.applicationutn2026_001;

import com.google.gson.annotations.SerializedName;

public class Autobus {
    @SerializedName("id_autobus")
    public int idAutobus;

    @SerializedName("placa")
    public String placa;

    @SerializedName("capacidad")
    public int capacidad;

    @SerializedName("modelo_anio")
    public int modeloAnio;

    @SerializedName("estado")
    public String estado;

    @Override
    public String toString() {
        return placa + " (Cap: " + capacidad + ")";
    }
}

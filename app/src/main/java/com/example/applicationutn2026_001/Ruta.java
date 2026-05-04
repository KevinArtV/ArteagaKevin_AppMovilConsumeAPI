package com.example.applicationutn2026_001;

import com.google.gson.annotations.SerializedName;

public class Ruta {
    @SerializedName("id_ruta")
    public int idRuta;

    @SerializedName("nombre_ruta")
    public String nombreRuta;

    @SerializedName("origen")
    public String origen;

    @SerializedName("destino")
    public String destino;

    @Override
    public String toString() {
        return nombreRuta + " (" + origen + " → " + destino + ")";
    }
}

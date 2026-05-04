package com.example.applicationutn2026_001;

import com.google.gson.annotations.SerializedName;

public class ViajeProgramado {
    @SerializedName("id_viaje")
    public int idViaje;

    @SerializedName("id_ruta")
    public int idRuta;

    @SerializedName("id_autobus")
    public int idAutobus;

    @SerializedName("id_conductor")
    public int idConductor;

    @SerializedName("fecha")
    public String fecha;

    @SerializedName("hora_salida")
    public String horaSalida;

    @SerializedName("hora_llegada")
    public String horaLlegada;

    @SerializedName("estado_viaje")
    public String estadoViaje;
}

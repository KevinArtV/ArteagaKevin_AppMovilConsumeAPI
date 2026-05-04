package com.example.applicationutn2026_001;

import com.google.gson.annotations.SerializedName;

public class Conductor {
    @SerializedName("id_conductor")
    public int idConductor;

    @SerializedName("nombre_completo")
    public String nombreCompleto;

    @SerializedName("licencia_conducir")
    public String licenciaConducir;

    @SerializedName("telefono")
    public String telefono;

    @SerializedName("fecha_contratacion")
    public String fechaContratacion;
}

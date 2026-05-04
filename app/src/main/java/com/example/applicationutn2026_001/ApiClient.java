package com.example.applicationutn2026_001;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.List;

import okhttp3.*;

public class ApiClient {
    private static final String BASE_URL = "https://wmdhptmfyqkgpwvizlmx.supabase.co/rest/v1/";
    private static final String API_KEY = "sb_secret_b28v36_zaUuWo5c_j-RiOw_vB8oLJ4S";
    private static final OkHttpClient client = new OkHttpClient();
    private static final Gson gson = new Gson();
    private static final MediaType JSON = MediaType.parse("application/json");

    // =============================================
    // CONDUCTORES
    // =============================================

    // GET /conductores - Obtener todos los conductores
    public static List<Conductor> getConductores() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "conductores?select=*")
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        return gson.fromJson(json, new TypeToken<List<Conductor>>() {}.getType());
    }

    // GET /conductores?id_conductor=eq.{id} - Obtener conductor por ID
    public static Conductor getConductorById(int id) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "conductores?id_conductor=eq." + id + "&select=*")
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        List<Conductor> list = gson.fromJson(json, new TypeToken<List<Conductor>>() {}.getType());
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    // POST /conductores - Crear conductor
    public static Conductor createConductor(Conductor conductor) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "conductores")
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Prefer", "return=representation")
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(gson.toJson(conductor), JSON))
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        List<Conductor> list = gson.fromJson(json, new TypeToken<List<Conductor>>() {}.getType());
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    // PATCH /conductores?id_conductor=eq.{id} - Actualizar conductor
    public static Conductor updateConductor(int id, Conductor conductor) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "conductores?id_conductor=eq." + id)
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Prefer", "return=representation")
                .addHeader("Content-Type", "application/json")
                .patch(RequestBody.create(gson.toJson(conductor), JSON))
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        List<Conductor> list = gson.fromJson(json, new TypeToken<List<Conductor>>() {}.getType());
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    // DELETE /conductores?id_conductor=eq.{id} - Eliminar conductor
    public static void deleteConductor(int id) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "conductores?id_conductor=eq." + id)
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .delete()
                .build();
        client.newCall(request).execute();
    }

    // =============================================
    // VIAJES PROGRAMADOS
    // =============================================

    // GET /viajes_programados?id_conductor=eq.{id} - Viajes de un conductor
    public static List<ViajeProgramado> getViajesByConductor(int idConductor) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "viajes_programados?id_conductor=eq." + idConductor + "&select=*&order=fecha.desc")
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        return gson.fromJson(json, new TypeToken<List<ViajeProgramado>>() {}.getType());
    }

    // POST /viajes_programados - Crear viaje
    public static ViajeProgramado createViaje(ViajeProgramado viaje) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "viajes_programados")
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Prefer", "return=representation")
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(gson.toJson(viaje), JSON))
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        List<ViajeProgramado> list = gson.fromJson(json, new TypeToken<List<ViajeProgramado>>() {}.getType());
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    // PATCH /viajes_programados?id_viaje=eq.{id} - Actualizar viaje
    public static ViajeProgramado updateViaje(int id, ViajeProgramado viaje) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "viajes_programados?id_viaje=eq." + id)
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Prefer", "return=representation")
                .addHeader("Content-Type", "application/json")
                .patch(RequestBody.create(gson.toJson(viaje), JSON))
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        List<ViajeProgramado> list = gson.fromJson(json, new TypeToken<List<ViajeProgramado>>() {}.getType());
        return (list != null && !list.isEmpty()) ? list.get(0) : null;
    }

    // DELETE /viajes_programados?id_viaje=eq.{id} - Eliminar viaje
    public static void deleteViaje(int id) throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "viajes_programados?id_viaje=eq." + id)
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .delete()
                .build();
        client.newCall(request).execute();
    }

    // =============================================
    // RUTAS (para Spinner)
    // =============================================

    // GET /rutas - Obtener todas las rutas
    public static List<Ruta> getRutas() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "rutas?select=*&order=nombre_ruta.asc")
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        return gson.fromJson(json, new TypeToken<List<Ruta>>() {}.getType());
    }

    // =============================================
    // AUTOBUSES (para Spinner)
    // =============================================

    // GET /autobuses - Obtener todos los autobuses
    public static List<Autobus> getAutobuses() throws Exception {
        Request request = new Request.Builder()
                .url(BASE_URL + "autobuses?select=*&order=placa.asc")
                .addHeader("apikey", API_KEY)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .build();
        ResponseBody body = client.newCall(request).execute().body();
        String json = body != null ? body.string() : "[]";
        return gson.fromJson(json, new TypeToken<List<Autobus>>() {}.getType());
    }
}

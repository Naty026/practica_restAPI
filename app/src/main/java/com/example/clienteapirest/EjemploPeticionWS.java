package com.example.clienteapirest;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.clienteapirest.webservice.PeticionesRed;
import com.example.clienteapirest.webservice.WebService;
import com.example.clienteapirest.webservice.modelo.Departamento;
import com.example.clienteapirest.webservice.respuestas.RespuestaListaDepartamentos;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;

public class EjemploPeticionWS extends AppCompatActivity {


    PeticionesRed peticionesRed;
    String tagLogCat ="WS";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ejemplo_peticion_ws);
        peticionesRed = PeticionesRed.getInstancia(getApplicationContext());

        // Preparamos los parámetros de la URL. Como ejemplo, aunque luego no lo usamos
        HashMap<String,String> parametros = new HashMap<>();
        // parametros.put("num_departamento","20");
        String endPoint = WebService.URL_Departamentos + Utilidades.generaParametrosURL(parametros);
        int metodo = Request.Method.GET;
        JsonObjectRequest jsObjRequest = new JsonObjectRequest(metodo, endPoint, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                if (response.length()>0) {
                    try{
                        if (response.getString(WebService.JSON.STATUS).equals(WebService.JSON.SUCCESS)) {
                            Gson gson = new GsonBuilder().create();
                            RespuestaListaDepartamentos respuestaListaDepartamentos = gson.fromJson(response.toString(), RespuestaListaDepartamentos.class);
                            if (respuestaListaDepartamentos.data !=null) {
                                List<Departamento> listaDepartamentos =  respuestaListaDepartamentos.data;

                                Log.i("WS",listaDepartamentos.toString());
                            }
                            else {
                                String mensajeError = "Sin departamentos ";
                                Toast.makeText(getApplicationContext(), mensajeError, Toast.LENGTH_SHORT).show();
                            }
                        } else { // status=fail o status=error
                            String mensajeError = "FAIL o ERROR en la petición => " + (response.has("data") ? response.getString("data") : response.getString("message"));
                            Utilidades.mostrar_error_peticion(getApplicationContext(),tagLogCat,mensajeError,metodo,endPoint,new Exception());
                        }
                    } catch (JSONException e) {
                        String mensajeError = "Error al procesar la petición ";
                        Utilidades.mostrar_error_peticion(getApplicationContext(),tagLogCat,mensajeError,metodo,endPoint,e);
                    }
                }
                else {
                    String mensajeError = "Error (SIN DATOS) en petición";
                    Utilidades.mostrar_error_peticion(getApplicationContext(),tagLogCat,mensajeError,metodo,endPoint,new Exception());
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                String mensajeError = "Error al lanzar la petición";
                Utilidades.mostrar_error_peticion(getApplicationContext(),tagLogCat,mensajeError,metodo,endPoint,error);
            }
        });

        peticionesRed.anhadirPeticionACola(jsObjRequest);
    }
}
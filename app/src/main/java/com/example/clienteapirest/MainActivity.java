package com.example.clienteapirest;

import android.content.Intent;
import android.media.RouteListingPreference;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.clienteapirest.webservice.PeticionesRed;
import com.example.clienteapirest.webservice.WebService;
import com.example.clienteapirest.webservice.modelo.Empleado;
import com.example.clienteapirest.webservice.respuestas.RespuestaListaEmpleados;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    PeticionesRed peticionesRed;
    ListView lv_empleados;
    FloatingActionButton fab_ins_empleado;
    List<Empleado> listaEmpleados;
    String tagLogCat = "WS";
    MenuItem action_edit;
    MenuItem action_delete;


    //ESTE ES EL SELECT
    void obtenerVisualizarEmpleados() {
        if (!Utilidades.hayConexionInternet(getApplicationContext())) {
            Toast.makeText(this, "No existe conexión a INTERNET", Toast.LENGTH_SHORT).show();
            return;
        }
        String endPoint = WebService.URL_Empleados;
        int metodo = Request.Method.GET;
        JsonObjectRequest peticionEmpleados = new JsonObjectRequest(metodo, endPoint, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                if (response.length() > 0) {
                    try {
                        if (response.getString(WebService.JSON.STATUS).equals(WebService.JSON.SUCCESS)) {
                            Gson gson = new GsonBuilder().create();
                            RespuestaListaEmpleados respuestaListaEmpleados = gson.fromJson(response.toString(), RespuestaListaEmpleados.class);
                            if (respuestaListaEmpleados.data != null) {
                                Log.i("WS", respuestaListaEmpleados.toString());
                                listaEmpleados = respuestaListaEmpleados.data;
                                ArrayAdapter<Empleado> adaptadorEmpleados = new ArrayAdapter<>(getApplicationContext(), android.R.layout.simple_list_item_1, listaEmpleados);
                                lv_empleados.setAdapter(adaptadorEmpleados);
                            } else {
                                String mensajeError = "Sin empleados ";
                                Toast.makeText(getApplicationContext(), mensajeError, Toast.LENGTH_SHORT).show();
                            }
                        } else { // status=fail o status=error
                            String mensajeError = "FAIL o ERROR en la petición => " + (response.has("data") ? response.getString("data") : response.getString("message"));
                            Utilidades.mostrar_error_peticion(getApplicationContext(), tagLogCat, mensajeError, metodo, endPoint, new Exception());
                        }

                    } catch (JSONException e) {
                        String mensajeError = "Error al procesar la petición ";
                        Utilidades.mostrar_error_peticion(getApplicationContext(), tagLogCat, mensajeError, metodo, endPoint, e);
                    }
                } else {
                    String mensajeError = "Error (SIN DATOS) en petición";
                    Utilidades.mostrar_error_peticion(getApplicationContext(), tagLogCat, mensajeError, metodo, endPoint, new Exception());
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                String mensajeError = "Error al lanzar la petición";
                Utilidades.mostrar_error_peticion(getApplicationContext(), tagLogCat, mensajeError, metodo, endPoint, error);
            }
        });

        peticionesRed.anhadirPeticionACola(peticionEmpleados);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        lv_empleados = findViewById(R.id.lv_empleados);
        fab_ins_empleado = findViewById(R.id.fab);
        registerForContextMenu(lv_empleados);


        lv_empleados.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // COMPLETAR
                if (action_edit.getItemId() == R.id.action_edit) {
                    Empleado e = listaEmpleados.get(position);
                    Intent it = new Intent(MainActivity.this, Edit_Ins_EmpleadoActivity.class);
                    it.putExtra("modo", "edit");
                    it.putExtra("num_empleado", e.num_empleado);
                    it.putExtra("nombre_empleado", e.nombre_empleado);
                    it.putExtra("puesto", e.puesto);
                    it.putExtra("num_jefe", e.num_jefe);
                    it.putExtra("fecha_alta", e.fecha_alta);
                    it.putExtra("salario", e.salario);
                    it.putExtra("comision", e.comision);
                    it.putExtra("num_departamento", e.num_departamento);
                    startActivity(it);
                }

            }
        });

        fab_ins_empleado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // COMPLETAR
                Intent it = new Intent(MainActivity.this, Edit_Ins_EmpleadoActivity.class);
                it.putExtra("modo", "insert");
                startActivity(it);
            }
        });

        peticionesRed = PeticionesRed.getInstancia(getApplicationContext());

        obtenerVisualizarEmpleados();
    }

    // Crear el menú contextual
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_contextual_item_lv, menu);

        action_edit = menu.findItem(R.id.action_edit);
        action_delete = menu.findItem(R.id.action_delete);

    }

    // Manejar las opciones seleccionadas del menú contextual
    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        int position = info.position;

        // COMPLETAR
        if (item.getItemId() == R.id.action_edit) {
            Toast.makeText(this, "Ir Editar empleado: " + listaEmpleados.get(position), Toast.LENGTH_SHORT).show();
            return true;
        } else if (item.getItemId() == R.id.action_delete) {
            Empleado e = listaEmpleados.get(position);

            // Confirmación opcional con AlertDialog
            new AlertDialog.Builder(this)
                    .setTitle("Eliminar empleado")
                    .setMessage("¿Seguro que quieres eliminar a " + e.nombre_empleado + "?")
                    .setPositiveButton("Sí", (dialog, which) -> eliminarEmpleado(e.num_empleado))
                    .setNegativeButton("No", null)
                    .show();


            return true;
        }

        return super.onContextItemSelected(item);
    }

    private void eliminarEmpleado(int numEmpleado) {
        if (!Utilidades.hayConexionInternet(getApplicationContext())) {
            Toast.makeText(this, "No existe conexión a INTERNET", Toast.LENGTH_SHORT).show();
            return;
        }
        HashMap<String, String> parametros = new HashMap<>();
        parametros.put("num_empleado", String.valueOf(numEmpleado));
        String endPoint = WebService.URL_Empleados + Utilidades.generaParametrosURL(parametros);
        int metodo = Request.Method.DELETE;

        JsonObjectRequest peticion_delete = new JsonObjectRequest(metodo, endPoint, null, response -> {
            try {
                if (response.getString(WebService.JSON.STATUS).equals(WebService.JSON.SUCCESS)) {
                    Toast.makeText(getApplicationContext(), "Empleado eliminado", Toast.LENGTH_SHORT).show();
                    obtenerVisualizarEmpleados();
                } else {
                    String mensajeError = "FAIL/ERROR: " +
                            (response.has("data") ? response.getString("data") : response.getString("message"));
                    Utilidades.mostrar_error_peticion(getApplicationContext(), tagLogCat, mensajeError, metodo, endPoint, new Exception());
                }
            } catch (JSONException e) {
                Utilidades.mostrar_error_peticion(getApplicationContext(), tagLogCat, "Error procesando respuesta", metodo, endPoint, e);
            }


        }, error -> {
            Utilidades.mostrar_error_peticion(getApplicationContext(), tagLogCat, "Error al lanzar la petición", metodo, endPoint, error);
        });

        peticionesRed.anhadirPeticionACola(peticion_delete);
    }
}
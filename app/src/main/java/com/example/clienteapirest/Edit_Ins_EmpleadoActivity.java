package com.example.clienteapirest;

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

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.clienteapirest.webservice.PeticionesRed;
import com.example.clienteapirest.webservice.WebService;

import org.json.JSONObject;

import java.util.HashMap;

public class Edit_Ins_EmpleadoActivity extends AppCompatActivity {

    EditText editTextNumeroEmpleado;
    EditText editTextNombreEmpleado;
    EditText editTextPuesto;
    EditText editTextNumJefe;
    EditText editTextFechaAlta;
    EditText editTextSalario;
    EditText editTextComision;
    EditText editTextNumDepartamento;
    Button guardarEmpleado;
    PeticionesRed peticionesRed;
    String modo;
    String tagLogCat = "WS";

    // COMPLETAR
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_ins_empleado);

        PeticionesRed peticionesRed = PeticionesRed.getInstancia(getApplicationContext());

        editTextNumeroEmpleado = findViewById(R.id.editTextNumeroEmpleado);
        editTextNombreEmpleado = findViewById(R.id.editTextNombreEmpleado);
        editTextPuesto = findViewById(R.id.editTextPuesto);
        editTextComision = findViewById(R.id.editTextComision);
        editTextNumDepartamento = findViewById(R.id.editTextNumDepartamento);
        editTextNumJefe = findViewById(R.id.editTextNumJefe);
        editTextFechaAlta = findViewById(R.id.editTextFechaAlta);
        editTextSalario = findViewById(R.id.editTextSalario);
        guardarEmpleado = findViewById(R.id.buttonGuardarEmpleado);

        modo = getIntent().getStringExtra("modo");

        if (modo.equals("edit")) {
            editTextNumeroEmpleado.setText(String.valueOf(getIntent().getStringExtra("num_empleado")));
            editTextNombreEmpleado.setText(getIntent().getStringExtra("nombre_empleado"));
            editTextPuesto.setText(getIntent().getStringExtra("puesto"));
            editTextNumJefe.setText(String.valueOf(getIntent().getStringExtra("num_jefe")));
            editTextFechaAlta.setText(getIntent().getStringExtra("fecha_alta"));
            editTextSalario.setText(String.valueOf(getIntent().getStringExtra("salario")));
            editTextComision.setText(String.valueOf(getIntent().getStringExtra("comision")));
            editTextNumDepartamento.setText(String.valueOf(getIntent().getStringExtra("num_departamento")));

            editTextNumeroEmpleado.setEnabled(false);

            guardarEmpleado.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if ("insert".equals(modo)) {
                        insertarEmpleado();
                    } else {
                        actualizarEmpleado();
                    }
                }

                //UPDATE
                private void actualizarEmpleado() {
                    int num_empleado = Integer.parseInt(editTextNumeroEmpleado.getText().toString());

                    HashMap<String, String> parametros = new HashMap<>();
                    parametros.put("num_empleado", String.valueOf(num_empleado));
                    String endPoint = WebService.URL_Empleados + Utilidades.generaParametrosURL(parametros);
                    int metodo = Request.Method.PUT;

                    try {
                        JSONObject body = new JSONObject();
                        body.put("nombre_empleado", editTextNombreEmpleado.getText().toString());
                        body.put("puesto", editTextPuesto.getText().toString());
                        body.put("num_jefe", editTextNumJefe.getText().toString());
                        body.put("fecha_alta", editTextFechaAlta.getText().toString());
                        body.put("salario", editTextSalario.getText().toString());
                        body.put("comision", editTextComision.getText().toString());
                        body.put("num_departamento", editTextNumDepartamento.getText().toString());

                        JsonObjectRequest peticion_update = new JsonObjectRequest(metodo, endPoint, body, response -> {
                            try {
                                if (response.getString(WebService.JSON.STATUS).equals(WebService.JSON.SUCCESS)) {
                                    Toast.makeText(getApplicationContext(), "Empleado actualizado", Toast.LENGTH_SHORT).show();
                                    finish();
                                } else {
                                    String mensajeError = "ERROR" + (response.has("data") ? response.getString("data") : response.getString("message"));
                                    Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", mensajeError, metodo, endPoint, new Exception());
                                }
                            } catch (Exception e) {
                                Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", "ERROR", metodo, endPoint, e);
                            }
                        }, error -> {
                            Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", "Error al lanzar la petición", metodo, endPoint, error);
                        });

                        peticionesRed.anhadirPeticionACola(peticion_update);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }

                //INSERT
                private void insertarEmpleado() {
                    String endPoint = WebService.URL_Empleados;
                    int metodo = Request.Method.POST;

                    try {
                        JSONObject body = null;
                        JsonObjectRequest peticion_insert = new JsonObjectRequest(metodo, endPoint, body, response -> {
                            try {
                                if (response.getString(WebService.JSON.STATUS).equals(WebService.JSON.SUCCESS)) {
                                    Toast.makeText(getApplicationContext(), "Empleado nuevo insertado", Toast.LENGTH_SHORT).show();
                                    finish();
                                } else {
                                    String mensajeError = "ERROR" + (response.has("data") ? response.getString("data") : response.getString("message"));
                                    Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", mensajeError, metodo, endPoint, new Exception());
                                }
                            } catch (Exception e) {
                                Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", "ERROR", metodo, endPoint, e);
                            }
                        }, error -> {
                            // It is safer to wrap the error logic in braces if it's complex,
                            // but the closing parenthesis must match the 'new JsonObjectRequest('
                            Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", "Error al lanzar la petición", metodo, endPoint, error);
                        }); // Closing the JsonObjectRequest constructor here

                        peticionesRed.anhadirPeticionACola(peticion_insert);
                        body = new JSONObject();

                        body.put("num_empleado", editTextNumeroEmpleado.getText().toString());
                        body.put("nombre_empleado", editTextNombreEmpleado.getText().toString());
                        body.put("puesto", editTextPuesto.getText().toString());
                        body.put("num_jefe", editTextNumJefe.getText().toString());
                        body.put("fecha_alta", editTextFechaAlta.getText().toString());
                        body.put("salario", editTextSalario.getText().toString());
                        body.put("comision", editTextComision.getText().toString());
                        body.put("num_departamento", editTextNumDepartamento.getText().toString());

                        JsonObjectRequest peticion = new JsonObjectRequest(metodo, endPoint, body, response -> {
                            try {
                                if (response.getString(WebService.JSON.STATUS).equals(WebService.JSON.SUCCESS)) {
                                    Toast.makeText(getApplicationContext(), "Emp`leado nuevo insertado", Toast.LENGTH_SHORT).show();
                                    finish();
                                } else {
                                    String mensajeError = "ERROR" + (response.has("data") ? response.getString("data") : response.getString("message"));
                                    Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", mensajeError, metodo, endPoint, new Exception());
                                }
                            } catch (Exception e) {
                                Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", "ERROR", metodo, endPoint, e);
                            }
                        }, error -> Utilidades.mostrar_error_peticion(getApplicationContext(), "WS", "Error al lanzar la petición", metodo, endPoint, error));

                        peticionesRed.anhadirPeticionACola(peticion);

                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }
            });
        }
    }
}

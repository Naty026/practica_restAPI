package com.example.clienteapirest.webservice.respuestas;

import com.example.clienteapirest.webservice.modelo.Empleado;

import java.util.List;

public class RespuestaListaEmpleados{
    public String status;
    public List<Empleado> data;

    @Override
    public String toString() {
        return "RespuestaListaEmpleados{" +
                "status='" + status + '\'' +
                ", data=" + data +
                '}';
    }
}

package com.example.clienteapirest.webservice.modelo;

import java.util.Date;

public class Empleado{
    public int num_empleado;
    public String nombre_empleado;
    public String puesto;
    public int num_jefe;
    public Date fecha_alta;
    public double salario;
    public double comision;
    public int num_departamento;

    @Override
    public String toString() {
        return "Empleado{" +
                "num_empleado=" + num_empleado +
                ", nombre_empleado='" + nombre_empleado + '\'' +
                ", puesto='" + puesto + '\'' +
                ", num_jefe=" + num_jefe +
                ", fecha_alta=" + fecha_alta +
                ", salario=" + salario +
                ", comision=" + comision +
                ", num_departamento=" + num_departamento +
                '}';
    }
}

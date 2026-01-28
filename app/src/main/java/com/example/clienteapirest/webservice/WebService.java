package com.example.clienteapirest.webservice;


public class WebService {
    public static final String CARPETA ="/web_service";
    public static final String SERVIDOR = "10.0.2.2"; // localhost en anfitrión del Emulador
    public static final String URL_Departamentos ="http://" + SERVIDOR + CARPETA + "/departamentos.php";
    public static final String URL_Empleados = "http://" + SERVIDOR + CARPETA + "/empleados.php";

    public final static class JSON {
        // Constantes para mensajes json. Formato: https://github.com/omniti-labs/jsend
        public final static String STATUS = "status"; // Puede ser: ERROR, FAIL, SUCCESS
        public final static String ERROR = "error"; // Error grave al intentar procesar la petición.
        public final static String MESSAGE = "message"; // Mensaje de error.
        public final static String CODE = "code"; // Código de error (opcional).

        public final static String FAIL = "fail"; // No se ha podido satisfacer la petición, mensaje en DATA.
        public final static String SUCCESS = "success"; // Todo OK
        public final static String DATA = "data"; // Se envían datos de respuesta con FAIL Y SUCCESS.
        public final static String SINDATOS = null;

    }
}

package com.lavadero.session;

import com.lavadero.model.Usuario;

public class SesionUsuario {

// Atributo
    private static Usuario usuarioActual;

// Métodos Getters y Setters
    public static Usuario getUsuario(){return usuarioActual;}
    public static void setUsuario(Usuario usuario){usuarioActual = usuario;}


// Método
    public static void cerrarSesion(){
        usuarioActual = null;
    }
}


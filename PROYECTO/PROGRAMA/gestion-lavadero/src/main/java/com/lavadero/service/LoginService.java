package com.lavadero.service;

import com.lavadero.dao.UsuarioDAO;
import com.lavadero.model.Usuario;
import com.lavadero.util.PasswordUtil;

public class LoginService {

// Atributo
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

// Método para comprobar si el username y la contraseña del login son correctas, devuelve el objeto usuario correspondiente
    public Usuario login(String username, String password) throws Exception {

        // Obtener el objeto usuario con el username pasado por parámetro y que esté ACTIVO
        Usuario usuario = usuarioDAO.findByUsername(username);

        if (usuario == null) {      // Usuario no encontrado
            return null;
        }

        // Comprobar si la contraseña pasada por parámetros es la misma que la obtenida en el objeto usuario
        boolean passwordCorrecta =
                PasswordUtil.checkPassword(password, usuario.getPassword());

        if (!passwordCorrecta) {    // Contraseña incorrecta
            return null;
        }

        return usuario;             // Devuelve el objeto usuario que corresponde al username y password
    }
}


package com.lavadero.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // Generar hash de contraseña
    public static String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // Verificar contraseña
    public static boolean checkPassword(String password, String hashedPassword) {
        return BCrypt.checkpw(password, hashedPassword);
    }
}


package com.lavadero.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Db {     // La hacemos final para que no se puedan modificar sus atributos

    // Atributos

    // Van a ser variables de entorno, variables que también están presentes fuera del programa
    private static final String HOST = System.getenv().getOrDefault("PG_HOST", "localhost"); // HOST es un equipo al cual nos vamos a conectar
    private static final String PORT = System.getenv().getOrDefault("PG_PORT", "5432"); // Puerto por el que vamos a acceder
    private static final String DB = System.getenv().getOrDefault("PG_DB", "Gestion_Lavadero"); // DB es la base de datos
    // Estas tres primeras variables es para saber a que base de datos me tengo que conectar (host, puerto y base de datos

    private static final String USER = System.getenv().getOrDefault("PG_USER", "postgres");
    // Variable USER, busca en el entorno si hay una PG_USER, y si no la hay le introducimos el usuario postgres
    private static final String PASS = System.getenv().getOrDefault("PG_PASS", "Infiniti69");
    // Variable PASS, busca en el entorno si hay una PG_PASS, y si no la hay le introducimos la contraseña que indiquemos
    // Estas dos últimas variables son para realizar la conexión (usuario y contraseña)

    private static final String URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB;
    // Componer URL para la conexión JDBC y postgresql, para localizar la base de datos desde JDBC


    // Constructor
    // Hacemos private al constructor para que no se puedan crear objetos de esta clase
    private Db(){
    }

    // Función de conexión
    public static Connection getConnection() throws SQLException{

        //objeto que va a guardar las propiedades de la conexión: usuario y contraseña
        Properties p = new Properties();
        p.setProperty("user", USER);
        p.setProperty("password", PASS);
        return DriverManager.getConnection(URL, p);
    }
} //END CLASS
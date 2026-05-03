package com.lavadero.dao;

import com.lavadero.db.Db;
import com.lavadero.model.Cisterna;
import com.lavadero.model.Cliente;
import com.lavadero.model.Usuario;
import com.lavadero.enums.Rol;
import com.lavadero.enums.EstadoGeneral;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

//------ CONSULTAS SQL ------//

    // Consulta SQL para insertar un usuario.
    private static final String INSERT_SQL = """
            INSERT INTO usuarios (username, password, rol)
            VALUES (?, ?, ?)
            RETURNING id, estado
            """;

    // Consulta SQL para obtener todos los usuarios ordenados por id.
    private static final String SELECT_ALL_SQL =
            "SELECT * FROM usuarios ORDER BY id";

    // Consulta SQL para obtener todos los usuarios "ACTIVO" ordenados por nombre.
    private static final String SELECT_ACTIVO_SQL = """
            SELECT *
            FROM usuarios
            WHERE estado = 'ACTIVO'
            ORDER BY username
            """;

    // Consulta SQL para obtener todos los usuarios "BAJA" ordenados por nombre.
    private static final String SELECT_BAJA_SQL = """
            SELECT *
            FROM usuarios
            WHERE estado = 'BAJA'
            ORDER BY username
            """;

    // Consulta SQL para buscar un usuario por su ID.
    private static final String SELECT_BY_ID_SQL =
            "SELECT * FROM usuarios WHERE id = ?";

    // Consulta SQL para buscar un usuario por su username y que esté "ACTIVO" (para login)
    private static final String SELECT_BY_USERNAME_SQL =
            "SELECT * FROM usuarios WHERE username = ? AND estado = 'ACTIVO'";

    // Consulta SQL para actualizar un usuario por su ID
    private static final String UPDATE_BY_ID_SQL = """
            UPDATE usuarios
            SET username = ?, password = ?, rol = ?
            WHERE id = ?
            """;

    // Consulta SQL para buscar usuarios por su username
    private static final String SEARCH_USERNAME_SQL = """        
            SELECT *
            FROM usuarios
            WHERE username ILIKE ?
            ORDER BY username
            """;

    // Consulta SQL para buscar usuarios por su Rol
    private static final String SELECT_BY_ROL_SQL = """
            SELECT *
            FROM usuarios
            WHERE rol = ?
            ORDER BY username
            """;

    // Consulta SQL para dar de baja (BAJA) un usuario
    private static final String SOFT_DELETE_SQL =
            "UPDATE usuarios SET estado = 'BAJA' WHERE id = ?";

    // Consulta SQL para dar de alta (ACTIVO) un usuario
    private static final String ACTIVATE_SQL =
            "UPDATE usuarios SET estado = 'ACTIVO' WHERE id = ?";

    // Consulta SQL para saber si existe un usuario con un username
    private static final String EXISTS_USERNAME_SQL =
            "SELECT COUNT(*) FROM usuarios WHERE username ILIKE ?";

    // Consulta SQL para eliminar un usuario, siempre y cuando no tenga lavados asociadas (método de abajo)
    private static final String DELETE_SQL =
            "DELETE FROM usuarios WHERE id = ?";

    // Consulta SQL para saber si un usuario tiene lavados asociados
    private static final String CHECK_LAVADOS_SQL =
            "SELECT COUNT(*) FROM lavados WHERE usuario_id = ?";

    /*-----------------------------
    LEE datos → executeQuery()
    MODIFICA datos → executeUpdate()
    SELECT  → executeQuery
    INSERT  → executeUpdate
    UPDATE  → executeUpdate
    DELETE  → executeUpdate
    -------------------------------*/

//------ MÉTODO PARA INSERTAR UN USUARIO ------//

    public void insert(Usuario u) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            // Después de hacer el insert se le pide a JDBC que nos devuelva la clave primaria generada automáticamente

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRol().name()); // .name() -> convierte el estado en texto (String).

            // Recuperar el ID generado por la Base de Datos
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    u.setId(idGenerado);  // Lo guardamos en el objeto Cliente
                    u.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));
                }
            }
        }
    }


//------ MÉTODO PARA LISTAR TODOS LOS USUARIOS ------//

    public List<Usuario> findAll() throws SQLException {

        // Devuelve una lista con todos los Usuarios de la tabla.
        // Nunca devuelve null; si no hay Usuarios, devuelve lista vacía.
        List<Usuario> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Usuario.
                lista.add(mapRow(rs));  // Añadimos el objeto Usuario a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS USUARIOS ACTIVOS ------//

    public List<Usuario> findAllActivo() throws SQLException {

        // Devuelve una lista con todos los usuarios activos de la tabla.
        // Nunca devuelve null; si no hay Usuarios, devuelve lista vacía.
        List<Usuario> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ACTIVO_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Usuario.
                lista.add(mapRow(rs));  // Añadimos el objeto Usuario a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS USUARIOS BAJA ------//

    public List<Usuario> findAllBaja() throws SQLException {

        // Devuelve una lista con todas las usuarios baja de la tabla.
        // Nunca devuelve null; si no hay Usuarios, devuelve lista vacía.
        List<Usuario> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BAJA_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Usuario.
                lista.add(mapRow(rs));  // Añadimos el objeto Usuario a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR UN USUARIO POR SU ID ------//

    public Usuario findById(int id) throws SQLException {

        // Devuelve el Usuario cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id);  // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Si rs.next() = true → hay fila. Avanzamos a ella y leemos sus columnas.
                    return mapRow(rs); // Obtenemos el objeto Usuario mediante el método mapRow
                }
                return null;  // Si no hay resultado, devolvemos null para indicar "no encontrado".
            }
        }
    }


//------ MÉTODO PARA LISTAR UN USUARIO POR SU USERNAME Y QUE ESTÉ ACTIVO  ------//

    public Usuario findByUsername(String username) throws SQLException {

        // Devuelve el Usuario cuyo username coincida con el parámetro.
        // Si no existe, devuelve null.

        try(Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(SELECT_BY_USERNAME_SQL)) {

            ps.setString(1, username);

            try(ResultSet rs = ps.executeQuery()){

                if(rs.next()){
                    // Si rs.next() = true → hay fila. Avanzamos a ella y leemos sus columnas.
                    return mapRow(rs);  // Obtenemos el objeto Usuario mediante el método mapRow
                }
                return null;     // Si no hay resultado, devolvemos null para indicar "no encontrado".
            }
        }
    }


//------ MÉTODO PARA ACTUALIZAR UN USUARIO ------//

    public int update(Usuario u) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_BY_ID_SQL)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPassword());
            ps.setString(3, u.getRol().name());
            ps.setInt(4, u.getId());

            return ps.executeUpdate(); // Devuelve el número de filas modificadas, el resultado es 0 cuando el ID no
        }                              // es encontrado en la base de datos, no debería ser mayor de 1 porque
    }                                  // el ID no se repite en la base de datos, solo se modifica una fila.


//------ MÉTODO PARA BUSCAR UN USUARIO POR SU NOMBRE ------//

    public List<Usuario> searchByUsername(String filtro) throws SQLException {

        String patron = "%" + filtro + "%";      // Cualquier texto que contenga "el valor de filtro" en cualquier posición
        List<Usuario> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_USERNAME_SQL)) {

            ps.setString(1, patron); // Asignar patrón al parámetro 1 (usuario)

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Usuario.
                    lista.add(mapRow(rs));  // Añadimos el objeto Usuario a la lista.
                }
            }
        }
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA BUSCAR UN USUARIO POR SU ROL ------//

    public List<Usuario> findByRol(Rol rol) throws SQLException {

        List<Usuario> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ROL_SQL)) {

            ps.setString(1, rol.name()); // Asignar Rol: ADMIN / OPERARIO

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Usuario.
                    lista.add(mapRow(rs));   // Añadimos el objeto Usuario a la lista.
                }
            }
        }
        return lista;   // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA DAR DE BAJA A UN USUARIO ------//

    public int softDelete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SOFT_DELETE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();  // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA DAR DE ALTA A UN USUARIO ------//

    public int activar(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(ACTIVATE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();  // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA COMPROBAR SI UN USUARIO EXISTE ------//

    public boolean existsByUsername(String username) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(EXISTS_USERNAME_SQL)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();                              // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;
                // Si el valor de la primera fila y columna (resultado de COUNT) es mayor que 0, en este caso
                // como máximo sería 1, significa que se ha encontrado un username igual y devuelve TRUE, si el resultado
                // de COUNT es 0, no se ha encontrado un username igual, devuelve FALSE
            }
        }
    }


//------ MÉTODO PARA ELIMINAR UN USUARIO (cuando no tenga lavados asociados) ------//

    public int delete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement psCheck = con.prepareStatement(CHECK_LAVADOS_SQL)) {

            psCheck.setInt(1, id);

            try (ResultSet rs = psCheck.executeQuery()) {
                rs.next();                             // Pasar el cursor de la primera fila para analizarla
                int count = rs.getInt(1);   // Obtener el valor de la primera columna de la fila actual, es decir el valor de la consulta

                if (count > 0) {        // Tiene lavados asociados

                    return 0;

                }else {                 // No tiene lavados asociadas, se elimina
                    try (PreparedStatement psDel = con.prepareStatement(DELETE_SQL)) {
                        psDel.setInt(1, id);

                        return psDel.executeUpdate(); // Devuelve el numero de filas afectadas = 1
                    }
                }
            }
        }
    }


//------ MAPEO DE USUARIO ------//

    private Usuario mapRow(ResultSet rs) throws SQLException {

        // Guardar como objeto Usuario cada uno de los Usuarios de la base de datos
        Usuario u = new Usuario();

        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPassword(rs.getString("password"));
        u.setRol(Rol.valueOf(rs.getString("rol")));
        u.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));

        return u;
    }
}//ENDCLASS

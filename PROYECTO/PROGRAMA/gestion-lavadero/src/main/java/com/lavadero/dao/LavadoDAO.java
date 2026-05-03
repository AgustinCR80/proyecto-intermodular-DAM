package com.lavadero.dao;

import com.lavadero.db.Db;
import com.lavadero.model.Cliente;
import com.lavadero.model.Lavado;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class
LavadoDAO {

//------ CONSULTAS SQL ------//

    // Consulta SQL BASE para todas las consultas de Lavados y así incluir la matrícula de la cisterna,
    // el nombre del cliente, nombre de la receta y el nombre del usuario
    private static final String BASE_SELECT_LAVADO = """
            SELECT
                l.*,
                c.matricula AS cisterna_matricula,
                cl.nombre AS cliente_nombre,
                r.nombre AS receta_nombre,
                u.username AS usuario_nombre
            FROM lavados l
            JOIN cisternas c ON l.cisterna_id = c.id
            JOIN clientes cl ON c.cliente_id = cl.id
            JOIN recetas r ON l.receta_id = r.id
            JOIN usuarios u ON l.usuario_id = u.id
            """;

    // Consulta SQL para insertar un lavado, la cisterna, receta y usuario asociados han de existir y estar activos
    private static final String INSERT_SQL = """
            INSERT INTO lavados (cisterna_id, receta_id, usuario_id, precio, observaciones)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id, fecha_inicio
            """;

    // Consulta SQL para actualizar un lavado por su ID, solo se puede actualizar, receta, precio y observaciones
    private static final String UPDATE_BY_ID_SQL = """
            UPDATE lavados
            SET receta_id = ?, precio = ?, observaciones = ?
            WHERE id = ?
            """;

    // Consulta SQL para obtener todos los lavados ordenadas por fecha descendente
    // Incluyendo la matrícula de la cisterna, el nombre del cliente, el nombre de la receta y el nombre del usuario
    private static final String SELECT_ALL_SQL =
            BASE_SELECT_LAVADO +  """
            ORDER BY l.fecha_inicio DESC
            """;

    // Consulta SQL para obtener los últimos 20 lavados ordenadas por fecha descendente
    // Incluyendo la matrícula de la cisterna, el nombre del cliente, el nombre de la receta y el nombre del usuario
    private static final String SELECT_LAST_TWENTY_SQL =
            BASE_SELECT_LAVADO +  """
            ORDER BY l.fecha_inicio DESC
            LIMIT 20
            """;

    // Consulta SQL para buscar un Lavado por su ID.
    // Incluyendo la matrícula de la cisterna, el nombre del cliente, el nombre de la receta y el nombre del usuario
    private static final String SELECT_BY_ID_SQL =
            BASE_SELECT_LAVADO +  """
            WHERE l.id = ?
            """;

    // Consulta SQL para buscar el historial de lavados de una Cisterna por su ID, ordenados por fecha descendente
    // Incluyendo la matrícula de la cisterna, el nombre del cliente, el nombre de la receta y el nombre del usuario
    private static final String SELECT_BY_CISTERNA_SQL =
            BASE_SELECT_LAVADO +  """
            WHERE l.cisterna_id = ?
            ORDER BY l.fecha_inicio DESC
            """;

    // Consulta SQL para buscar el historial de lavados de un Usuario por su ID, ordenados por fecha descendente
    // Incluyendo la matrícula de la cisterna, el nombre del cliente, el nombre de la receta y el nombre del usuario
    private static final String SELECT_BY_USUARIO_SQL =
            BASE_SELECT_LAVADO +  """
            WHERE l.usuario_id = ?
            ORDER BY l.fecha_inicio DESC
            """;

    // Consulta SQL para buscar el historial de lavados de una Receta por su ID, ordenados por fecha descendente
    // Incluyendo la matrícula de la cisterna, el nombre del cliente, el nombre de la receta y el nombre del usuario
    private static final String SELECT_BY_RECETA_SQL =
            BASE_SELECT_LAVADO +  """
            WHERE l.receta_id = ?
            ORDER BY l.fecha_inicio DESC
            """;

    // Consulta SQL para buscar el historial de lavados de un Cliente por su ID, ordenados por fecha descendente
    // Incluyendo la matrícula de la cisterna, el nombre del cliente, el nombre de la receta y el nombre del usuario
    private static final String SELECT_BY_CLIENTE_SQL =
            BASE_SELECT_LAVADO +  """
            WHERE c.cliente_id = ?
            ORDER BY l.fecha_inicio DESC
            """;

    // Consulta SQL para buscar lavados entre fechas de inicio
    // Incluyendo la matrícula de la cisterna, el nombre del cliente, el nombre de la receta y el nombre del usuario
    private static final String SEARCH_BY_FECHA_SQL =
            BASE_SELECT_LAVADO +  """
            WHERE fecha_inicio >= ? AND fecha_inicio <= ?
            ORDER BY fecha_inicio
            """;

    // Consulta SQL para eliminar un lavado
    private static final String DELETE_SQL =
            "DELETE FROM lavados WHERE id = ?";

/*-----------------------------
    LEE datos → executeQuery()
    MODIFICA datos → executeUpdate()
    SELECT  → executeQuery
    INSERT  → executeUpdate
    UPDATE  → executeUpdate
    DELETE  → executeUpdate
    -------------------------------*/


//------ MÉTODO PARA INSERTAR UN LAVADO ------//

    public void insert(Lavado l) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            // Después de hacer el insert se le pide a JDBC que nos devuelva la clave primaria generada automáticamente

            ps.setInt(1, l.getCisternaId());
            ps.setInt(2, l.getRecetaId());
            ps.setInt(3, l.getUsuarioId());
            ps.setBigDecimal(4, l.getPrecio());
            ps.setString(5, l.getObservaciones());

            // Recuperar el ID generado por la Base de Datos y la fecha del lavado
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    l.setId(rs.getInt(1)); // Lo guardamos en el objeto Lavado
                    l.setFechaInicio(rs.getTimestamp("fecha_inicio").toLocalDateTime());
                }
            }
        }
    }


//------ MÉTODO PARA ACTUALIZAR UN LAVADO ------//

    public int update(Lavado l) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_BY_ID_SQL)) {

            ps.setInt(1, l.getRecetaId());
            ps.setBigDecimal(2, l.getPrecio());
            ps.setString(3, l.getObservaciones());
            ps.setInt(4, l.getId());

            return ps.executeUpdate(); // Devuelve el número de filas modificadas, el resultado es 0 cuando el ID no
        }                              // es encontrado en la base de datos, no debería ser mayor de 1 porque
    }                                  // el ID no se repite en la base de datos, solo se modifica una fila.


//------ MÉTODO PARA LISTAR TODOS LOS LAVADOS ------//

    public List<Lavado> findAll() throws SQLException {

        // Devuelve una lista con todos los lavados de la tabla.
        // Nunca devuelve null; si no hay lavados, devuelve lista vacía.
        List<Lavado> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Lavado.
                lista.add(mapRow(rs)); // Añadimos el objeto Lavado a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


    //------ MÉTODO PARA LISTAR LOS ÚLTIMOS 20 LAVADOS ------//

    public List<Lavado> findLastTwenty() throws SQLException {

        // Devuelve una lista con todos los lavados de la tabla.
        // Nunca devuelve null; si no hay lavados, devuelve lista vacía.
        List<Lavado> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_LAST_TWENTY_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Lavado.
                lista.add(mapRow(rs)); // Añadimos el objeto Lavado a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR UN LAVADO POR SU ID------//

    public Lavado findById(int id) throws SQLException {

        // Devuelve el Lavado cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id);  // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Si rs.next() = true → hay fila. Avanzamos a ella y leemos sus columnas.
                    return mapRow(rs); // Obtenemos el objeto Lavado mediante el método mapRow
                }
                return null;  // Si no hay resultado, devolvemos null para indicar "no encontrado".
            }
        }
    }


//------ MÉTODO PARA LISTAR LOS LAVADOS DE UNA CISTERNA POR SU ID------//

    public List<Lavado> findByCisterna(int cisternaId) throws SQLException {

        // Devuelve una lista con todos los lavados de la tabla.
        // Nunca devuelve null; si no hay lavados, devuelve lista vacía.
        List<Lavado> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_CISTERNA_SQL)){

            ps.setInt(1, cisternaId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Lavado.
                    lista.add(mapRow(rs)); // Añadimos el objeto Lavado a la lista.
                }
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS LAVADOS DE UN USUARIO POR SU ID------//

    public List<Lavado> findByUsuario(int usuarioId) throws SQLException {

        // Devuelve una lista con todos los lavados de la tabla.
        // Nunca devuelve null; si no hay lavados, devuelve lista vacía.
        List<Lavado> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_USUARIO_SQL)){

            ps.setInt(1, usuarioId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Lavado.
                    lista.add(mapRow(rs)); // Añadimos el objeto Lavado a la lista.
                }
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS LAVADOS DE UNA RECETA POR SU ID------//

    public List<Lavado> findByReceta(int recetaId) throws SQLException {

        // Devuelve una lista con todos los lavados de la tabla.
        // Nunca devuelve null; si no hay lavados, devuelve lista vacía.
        List<Lavado> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_RECETA_SQL)){

            ps.setInt(1, recetaId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Lavado.
                    lista.add(mapRow(rs)); // Añadimos el objeto Lavado a la lista.
                }
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


    //------ MÉTODO PARA LISTAR LOS LAVADOS DE UN CLIENTE POR SU ID------//

    public List<Lavado> findByCliente(int clienteId) throws SQLException {

        // Devuelve una lista con todos los lavados de la tabla.
        // Nunca devuelve null; si no hay lavados, devuelve lista vacía.
        List<Lavado> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_CLIENTE_SQL)){

            ps.setInt(1, clienteId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Lavado.
                    lista.add(mapRow(rs)); // Añadimos el objeto Lavado a la lista.
                }
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA BUSCAR LAVADOS POR RANGO DE FECHAS DE INICIO ------//

    public List<Lavado> searchByDate(LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {

        List<Lavado> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_BY_FECHA_SQL)) {

            ps.setTimestamp(1, Timestamp.valueOf(fechaInicio.atStartOfDay())); // Asignar fecha Inicio
            ps.setTimestamp(2, Timestamp.valueOf(fechaFin.plusDays(1).atStartOfDay())); // Asignar fecha final

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Lavado.
                    lista.add(mapRow(rs));  // Añadimos el objeto Lavado a la lista.
                }
            }
        }
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA ELIMINAR UN LAVADO ------//

    public int delete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();  // Devuelve el número de filas modificadas
        }
    }


//------ MAPEO DE LAVADO ------//
    private Lavado mapRow(ResultSet rs) throws SQLException {

        // Guardar como objeto Lavado cada una de los Lavados de la base de datos
        Lavado l = new Lavado();

        l.setId(rs.getInt("id"));
        l.setCisternaId(rs.getInt("cisterna_id"));
        l.setRecetaId(rs.getInt("receta_id"));
        l.setUsuarioId(rs.getInt("usuario_id"));

        l.setFechaInicio(rs.getTimestamp("fecha_inicio").toLocalDateTime());
        l.setObservaciones(rs.getString("observaciones"));

        l.setCisternaMatricula(rs.getString("cisterna_matricula"));
        l.setRecetaNombre(rs.getString("receta_nombre"));
        l.setUsuarioNombre(rs.getString("usuario_nombre"));
        l.setClienteNombre(rs.getString("cliente_nombre"));
        l.setPrecio(rs.getBigDecimal("precio"));

        return l;
    }
}//ENDCLASS

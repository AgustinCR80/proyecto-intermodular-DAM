package com.lavadero.dao;

import com.lavadero.db.Db;
import com.lavadero.enums.EstadoGeneral;
import com.lavadero.model.Receta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecetaDAO {

//------ CONSULTAS SQL ------//

    // Consulta SQL para insertar una receta.
    private static final String INSERT_SQL = """
            INSERT INTO recetas (nombre, tipo, descripcion, tiempo)
            VALUES (?, ?, ?, ?)
            RETURNING id, estado
            """;

    // Consulta SQL para comprobar si existe una receta con ese nombre
    private static final String CHECK_NOMBRE_SQL =
            "SELECT COUNT(*) FROM recetas WHERE nombre ILIKE ?";
            // ILIKE -> no distingue de mayúsculas y minúsculas

    // Consulta SQL para comprobar si una receta es 'BAJA' por su Id
    private static final String CHECK_BAJA_SQL = """
            SELECT COUNT(*)
            FROM recetas
            WHERE estado = 'BAJA' and id = ?
            """;

    // Consulta SQL para obtener todas las recetas ordenadas por id.
    private static final String SELECT_ALL_SQL =
            "SELECT * FROM recetas ORDER BY id";

    // Consulta SQL para obtener todas las recetas "ACTIVO" ordenados por nombre.
    private static final String SELECT_ACTIVO_SQL = """
            SELECT *
            FROM recetas
            WHERE estado = 'ACTIVO'
            ORDER BY nombre
            """;

    // Consulta SQL para obtener todas las recetas "BAJA" ordenados por nombre.
    private static final String SELECT_BAJA_SQL = """
            SELECT *
            FROM recetas
            WHERE estado = 'BAJA'
            ORDER BY nombre
            """;

    // Consulta SQL para buscar una receta por su ID.
    private static final String SELECT_BY_ID_SQL =
            "SELECT * FROM recetas WHERE id = ?";

    // Consulta SQL para actualizar una receta por su ID
    private static final String UPDATE_BY_ID_SQL = """
            UPDATE recetas
            SET nombre = ?, tipo = ?, descripcion = ?, tiempo = ?
            WHERE id = ?
            """;

    // Consulta SQL para buscar recetas por su nombre
    private static final String SEARCH_SQL =
            "SELECT * FROM recetas WHERE nombre ILIKE ? ORDER BY nombre";

    // Consulta SQL para dar de baja una receta
    private static final String SOFT_DELETE_SQL =
            "UPDATE recetas SET estado = 'BAJA' WHERE id = ?";

    // Consulta SQL para dar de alta (ACTIVO) una receta
    private static final String ACTIVATE_SQL =
            "UPDATE recetas SET estado = 'ACTIVO' WHERE id = ?";

    // Consulta SQL para eliminar una receta, siempre y cuando no tenga lavados asociados (método de abajo)
    private static final String DELETE_SQL =
            "DELETE FROM recetas WHERE id = ?";

    // Consulta SQL para saber si una receta tiene lavados asociados
    private static final String CHECK_LAVADOS_SQL =
            "SELECT COUNT(*) FROM lavados WHERE receta_id = ?";


     /*-----------------------------
    LEE datos → executeQuery()
    MODIFICA datos → executeUpdate()
    SELECT  → executeQuery
    INSERT  → executeUpdate
    UPDATE  → executeUpdate
    DELETE  → executeUpdate
    -------------------------------*/


//------ MÉTODO PARA INSERTAR UNA RECETA ------//

    public void insert(Receta r) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            // Después de hacer el insert se le pide a JDBC que nos devuelva la clave primaria generada automáticamente

            ps.setString(1, r.getNombre());
            ps.setString(2, r.getTipo());
            ps.setString(3, r.getDescripcion());
            ps.setInt(4, r.getTiempo());

            // Recuperar el ID generado por la Base de Datos
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    r.setId(idGenerado);  // Lo guardamos en el objeto Producto
                    r.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));
                }
            }
        }
    }


//------ MÉTODO PARA COMPROBAR SI UNA RECETA YA EXISTE------//

    public boolean nombreExists(String nombre) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(CHECK_NOMBRE_SQL)) {

            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();          // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;
                // Si el valor de la primera fila y columna (resultado de COUNT) es mayor que 0, en este caso
                // como máximo sería 1, significa que se ha encontrado un nombre igual y devuelve TRUE, si el resultado
                // de COUNT es 0, no se ha encontrado un nombre igual, devuelve FALSE
            }
        }
    }


//------ MÉTODO PARA COMPROBAR SI UNA RECETA ES 'BAJA' POR SU ID ------//

    public boolean findRecetaBajaById(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(CHECK_BAJA_SQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();                              // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;
                // Si el valor de la primera fila y columna (resultado de COUNT) es mayor que 0, en este caso
                // como máximo sería 1, significa que se ha encontrado un id igual y devuelve TRUE, si el resultado
                // de COUNT es 0, no se ha encontrado un id igual, devuelve FALSE
            }
        }
    }


//------ MÉTODO PARA LISTAR TODAS LAS RECETAS ------//

    public List<Receta> findAll() throws SQLException {

        // Devuelve una lista con todas las recetas de la tabla.
        // Nunca devuelve null; si no hay productos, devuelve lista vacía.
        List<Receta> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Receta.
                lista.add(mapRow(rs));  // Añadimos el objeto Receta a la lista.
            }
        }
        return lista; // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LAS RECETAS ACTIVOS ------//

    public List<Receta> findAllActivo() throws SQLException {

        // Devuelve una lista con todas las recetas activos de la tabla.
        // Nunca devuelve null; si no hay Recetas, devuelve lista vacía.
        List<Receta> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ACTIVO_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Receta.
                lista.add(mapRow(rs));  // Añadimos el objeto Receta a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LAS RECETAS BAJA ------//

    public List<Receta> findAllBaja() throws SQLException {

        // Devuelve una lista con todas las recetas baja de la tabla.
        // Nunca devuelve null; si no hay Recetas, devuelve lista vacía.
        List<Receta> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BAJA_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Receta.
                lista.add(mapRow(rs));  // Añadimos el objeto Receta a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR UNA RECETA POR SU ID------//

    public Receta findById(int id) throws SQLException {

        // Devuelve la receta cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id);       // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    // Si rs.next() = true → hay fila. Avanzamos a ella y leemos sus columnas.
                    return mapRow(rs);  // Obtenemos el objeto Receta mediante el método mapRow
                }
                return null;   // Si no hay resultado, devolvemos null para indicar "no encontrado".
            }
        }
    }


//------ MÉTODO PARA ACTUALIZAR UNA RECETA ------//

    public int update(Receta r) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_BY_ID_SQL)) {

            ps.setString(1, r.getNombre());
            ps.setString(2, r.getTipo());
            ps.setString(3, r.getDescripcion());
            ps.setInt(4, r.getTiempo());
            ps.setInt(5, r.getId());

            return ps.executeUpdate(); // Devuelve el número de filas modificadas, el resultado es 0 cuando el ID no
        }                              // es encontrado en la base de datos, no debería ser mayor de 1 porque
    }                                  // el ID no se repite en la base de datos, solo se modifica una fila.


//------ MÉTODO PARA BUSCAR UNA RECETA POR SU NOMBRE -----//

    public List<Receta> searchByNombre(String nombre) throws SQLException {

        List<Receta> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_SQL)) {

            // Cualquier texto que contenga "el valor del parámetro nombre" en cualquier posición
            ps.setString(1, "%" + nombre + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Producto.
                    lista.add(mapRow(rs));  // Añadimos el objeto Producto a la lista.
                }
            }
        }
        return lista;  // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA DAR DE BAJA UNA RECETA------//

    public int softDelete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SOFT_DELETE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();   // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA DAR DE ALTA UNA RECETA------//

    public int activar(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(ACTIVATE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();   // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA ELIMINAR UNA RECETA (cuando no tenga lavados asociados) ------//

    public int delete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement psCheck = con.prepareStatement(CHECK_LAVADOS_SQL)) {

            psCheck.setInt(1, id);

            try (ResultSet rs = psCheck.executeQuery()) {
                rs.next();                             // Pasar el cursor de la primera fila para analizarla
                int count = rs.getInt(1);   // Obtener el valor de la primera columna de la fila actual, es decir el valor de la consulta

                if (count > 0) {        // Tiene lavados asociados

                    return 0;

                }else {                 // No tiene lavados asociados, se elimina
                    try (PreparedStatement psDel = con.prepareStatement(DELETE_SQL)) {
                        psDel.setInt(1, id);

                        return psDel.executeUpdate(); // Devuelve el número de filas afectadas = 1
                    }
                }
            }
        }
    }


//------ MAPEO DE RECETA ------//

    private Receta mapRow(ResultSet rs) throws SQLException {

        // Guardar como objeto Receta cada una de las Recetas de la base de datos
        Receta r = new Receta();

        r.setId(rs.getInt("id"));
        r.setNombre(rs.getString("nombre"));
        r.setTipo(rs.getString("tipo"));
        r.setDescripcion(rs.getString("descripcion"));
        r.setTiempo(rs.getInt("tiempo"));
        r.setEstado(EstadoGeneral.valueOf(rs.getString("estado"))); // Obtenemos el valor de estado: ACTIVO o BAJA

        return r;
    }
}//ENDCLASS

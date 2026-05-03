package com.lavadero.dao;

import com.lavadero.db.Db;
import com.lavadero.enums.EstadoGeneral;
import com.lavadero.model.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

//------ CONSULTAS SQL ------//

    // Consulta SQL para insertar un producto.
    private static final String INSERT_SQL = """
            INSERT INTO productos (nombre, precio, descripcion)
            VALUES (?, ?, ?)
            RETURNING id, estado
            """;

    // Consulta SQL para comprobar si existe un producto con ese nombre
    private static final String CHECK_NOMBRE_SQL =
            "SELECT COUNT(*) FROM cisternas WHERE nombre ILIKE ?";
            // ILIKE -> no distingue de mayúsculas y minúsculas

    // Consulta SQL para obtener todos los productos ordenados por id.
    private static final String SELECT_ALL_SQL =
            "SELECT * FROM productos ORDER BY id";

    // Consulta SQL para obtener todos los productos "ACTIVO" ordenados por nombre.
    private static final String SELECT_ACTIVO_SQL = """
            SELECT *
            FROM productos
            WHERE estado = 'ACTIVO'
            ORDER BY nombre
            """;

    // Consulta SQL para obtener todos los productos "BAJA" ordenados por nombre.
    private static final String SELECT_BAJA_SQL = """
            SELECT *
            FROM productos
            WHERE estado = 'BAJA'
            ORDER BY nombre
            """;

    // Consulta SQL para buscar un producto por su ID.
    private static final String SELECT_BY_ID_SQL =
            "SELECT * FROM productos WHERE id = ?";

    // Consulta SQL para actualizar un producto por su ID
    private static final String UPDATE_BY_ID_SQL = """
            UPDATE productos
            SET nombre = ?, precio = ?, descripcion = ?
            WHERE id=?
            """;

    // Consulta SQL para buscar productos por su nombre
    private static final String SEARCH_SQL = """        
            SELECT *
            FROM productos
            WHERE nombre ILIKE ?
            ORDER BY nombre
            """;

    // Consulta SQL para dar de baja un producto
    private static final String SOFT_DELETE_SQL =
            "UPDATE productos SET estado='BAJA' WHERE id = ?";

    // Consulta SQL para dar de alta (ACTIVO) un producto
    private static final String ACTIVATE_SQL =
            "UPDATE productos SET estado = 'ACTIVO' WHERE id = ?";

    // Consulta SQL para eliminar un producto, siempre y cuando no esté en una receta (método de abajo)
    private static final String DELETE_SQL =
            "DELETE FROM productos WHERE id = ?";

    // Consulta SQL para saber si un producto está utilizándose en una receta
    private static final String CHECK_DETALLE_RECETA_SQL =
            "SELECT COUNT(*) FROM detalle_receta WHERE producto_id = ?";


    /*-----------------------------
    LEE datos → executeQuery()
    MODIFICA datos → executeUpdate()
    SELECT  → executeQuery
    INSERT  → executeUpdate
    UPDATE  → executeUpdate
    DELETE  → executeUpdate
    -------------------------------*/


//------ MÉTODO PARA INSERTAR UN PRODUCTO ------//

    public void insert(Producto p) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            // Después de hacer el insert se le pide a JDBC que nos devuelva la clave primaria generada automáticamente

            ps.setString(1, p.getNombre());
            ps.setBigDecimal(2, p.getPrecio());
            ps.setString(3, p.getDescripcion());

            // Recuperar el ID generado por la Base de Datos
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    p.setId(idGenerado);  // Lo guardamos en el objeto Producto
                    p.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));
                }
            }
        }
    }


//------ MÉTODO PARA COMPROBAR SI UN PRODUCTO YA EXISTE------//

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


//------ MÉTODO PARA LISTAR TODOS LOS PRODUCTOS ------//

    public List<Producto> findAll() throws SQLException {

        // Devuelve una lista con todos los productos de la tabla.
        // Nunca devuelve null; si no hay productos, devuelve lista vacía.
        List<Producto> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Producto.
                lista.add(mapRow(rs));  // Añadimos el objeto Producto a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS PRODUCTOS ACTIVOS ------//

    public List<Producto> findAllActivo() throws SQLException {

        // Devuelve una lista con todas los productos activos de la tabla.
        // Nunca devuelve null; si no hay Productos, devuelve lista vacía.
        List<Producto> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ACTIVO_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Producto.
                lista.add(mapRow(rs));  // Añadimos el objeto Producto a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS PRODUCTOS BAJA ------//

    public List<Producto> findAllBaja() throws SQLException {

        // Devuelve una lista con todas los productos baja de la tabla.
        // Nunca devuelve null; si no hay Productos, devuelve lista vacía.
        List<Producto> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BAJA_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Producto.
                lista.add(mapRow(rs));  // Añadimos el objeto Producto a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }

//------ MÉTODO PARA LISTAR UN PRODUCTO POR SU ID------//

    public Producto findById(int id) throws SQLException {

        // Devuelve el Producto cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id);    // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    // Si rs.next() = true → hay fila. Avanzamos a ella y leemos sus columnas.
                    return mapRow(rs);  // Obtenemos el objeto Producto mediante el método mapRow
                }
                return null;    // Si no hay resultado, devolvemos null para indicar "no encontrado".
            }
        }
    }


//------ MÉTODO PARA ACTUALIZAR UN PRODUCTO ------//

    public int update(Producto p) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_BY_ID_SQL)) {

            ps.setString(1, p.getNombre());
            ps.setBigDecimal(2, p.getPrecio());
            ps.setString(3, p.getDescripcion());
            ps.setInt(4, p.getId());

            return ps.executeUpdate(); // Devuelve el número de filas modificadas, el resultado es 0 cuando el ID no
        }                              // es encontrado en la base de datos, no debería ser mayor de 1 porque
    }                                  // el ID no se repite en la base de datos, solo se modifica una fila.



//------ MÉTODO PARA BUSCAR UN PRODUCTO POR SU NOMBRE -----//

    public List<Producto> searchByNombre(String nombre) throws SQLException {

        List<Producto> lista = new ArrayList<>();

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
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA DAR DE BAJA A UN PRODUCTO ------//

    public int softDelete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SOFT_DELETE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();   // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA DAR DE ALTA UN PRODUCTO ------//

    public int activar(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(ACTIVATE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();  // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA ELIMINAR UN PRODUCTO (cuando no tenga recetas asociadas) ------//

    public int delete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement psCheck = con.prepareStatement(CHECK_DETALLE_RECETA_SQL)) {

            psCheck.setInt(1, id);

            try (ResultSet rs = psCheck.executeQuery()) {
                rs.next();                             // Pasar el cursor de la primera fila para analizarla
                int count = rs.getInt(1);   // Obtener el valor de la primera columna de la fila actual, es decir el valor de la consulta

                if (count > 0) {        // Tiene recetas asociadas

                    return 0;

                }else {                 // No tiene recetas asociadas, se elimina
                    try (PreparedStatement psDel = con.prepareStatement(DELETE_SQL)) {
                        psDel.setInt(1, id);

                        return psDel.executeUpdate(); // Devuelve el numero de filas afectadas = 1
                    }
                }
            }
        }
    }


//------ MAPEO DE PRODUCTO ------//

    private Producto mapRow(ResultSet rs) throws SQLException {

        // Guardar como objeto Producto cada uno de los Productos de la base de datos
        Producto p = new Producto();

        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setPrecio(rs.getBigDecimal("precio"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setEstado(EstadoGeneral.valueOf(rs.getString("estado"))); // Obtenemos el valor de estado: ACTIVO o BAJA

        return p;
    }
}//ENDCLASS

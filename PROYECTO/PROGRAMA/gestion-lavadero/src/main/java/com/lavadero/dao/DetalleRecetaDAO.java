package com.lavadero.dao;

import com.lavadero.db.Db;
import com.lavadero.model.DetalleReceta;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleRecetaDAO {

//------ CONSULTAS SQL ------//

    // Consulta SQL para insertar un registro en DetalleReceta.
    private static final String INSERT_SQL = """
            INSERT INTO detalle_receta (receta_id, producto_id, cantidad)
            VALUES (?, ?, ?)
            """;

    // Consulta SQL para comprobar si ya existe un detalle receta
    private static final String CHECK_DUPLICADO_SQL =
            "SELECT COUNT(*) FROM detalle_receta WHERE receta_id = ? AND producto_id = ?";

    // Consulta SQL para comprobar que la receta existe y está ACTIVO
    private static final String CHECK_RECETA_ACTIVO_SQL =
            "SELECT COUNT(*) FROM recetas WHERE id = ? AND estado = 'ACTIVO'";

    // Consulta SQL para comprobar que el producto existe y está ACTIVO
    private static final String CHECK_PRODUCTO_ACTIVO_SQL =
            "SELECT COUNT(*) FROM productos WHERE id = ? AND estado = 'ACTIVO'";

    // Consulta SQL para obtener los detalles de una receta por su receta_id, se obtiene el nombre del producto y su precio
    private static final String SELECT_BY_RECETA_ID = """
            SELECT
                dr.receta_id,
                dr.producto_id,
                dr.cantidad,
                r.nombre AS receta_nombre,
                p.nombre AS producto_nombre,
                p.precio
            FROM detalle_receta dr
            JOIN productos p ON p.id = dr.producto_id
            JOIN recetas r ON r.id = dr.receta_id
            WHERE dr.receta_id = ?
            ORDER BY p.nombre
            """;

    // Consulta SQL para obtener un producto en todas las recetas por producto_id, se obtiene el nombre de la receta, del producto y su precio
    private static final String SELECT_BY_PRODUCTO_ID = """
            SELECT
                dr.receta_id,
                dr.producto_id,
                dr.cantidad,
                r.nombre AS receta_nombre,
                p.nombre AS producto_nombre,
                p.precio
            FROM detalle_receta dr
            JOIN productos p ON p.id = dr.producto_id
            JOIN recetas r ON r.id = dr.receta_id
            WHERE dr.producto_id = ?
            ORDER BY p.nombre
            """;

    // Consulta SQL para actualizar la cantidad de un registro en DetalleReceta.
    private static final String UPDATE_SQL = """
            UPDATE detalle_receta
            SET cantidad = ?
            WHERE receta_id = ? AND producto_id = ?
            """;

    // Consulta para SQL eliminar un registro en DetalleReceta.
    private static final String DELETE_SQL = """
            DELETE FROM detalle_receta
            WHERE receta_id = ? AND producto_id = ?
            """;

    // Consulta para SQL eliminar los registros después de dar de baja un Producto.
    private static final String DELETE_PRODUCTO_SQL = """
            DELETE FROM detalle_receta
            WHERE producto_id = ?
            """;

     /*-----------------------------
    LEE datos → executeQuery()
    MODIFICA datos → executeUpdate()
    SELECT  → executeQuery
    INSERT  → executeUpdate
    UPDATE  → executeUpdate
    DELETE  → executeUpdate
    -------------------------------*/


//------ MÉTODO PARA INSERTAR UN DETALLE RECETA ------//

    public int insert(DetalleReceta dr) throws SQLException {

        // Comprobar que la receta existe y está ACTIVO
        if(!recetaExistsActivo(dr.getRecetaId()))
            return 1;

        // Comprobar que el producto existe y está ACTIVO
        if(!productoExistsActivo(dr.getProductoId()))
            return 2;

        // Comprobar si ya existe un detalle receta con el mismo recetaId y productoId
        if(productoRecetaExists(dr.getRecetaId(), dr.getProductoId()))
            return 3;

        // Insertar detalle receta
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {

            ps.setInt(1, dr.getRecetaId());
            ps.setInt(2, dr.getProductoId());
            ps.setBigDecimal(3, dr.getCantidad());

            ps.executeUpdate();

            return 4;
        }
    }


//------ MÉTODO PARA COMPROBAR SI LA RECETA ESTÁ ACTIVO Y EXISTE ------//

    public boolean recetaExistsActivo(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(CHECK_RECETA_ACTIVO_SQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();                           // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;  // Si el valor de COUNT es 1 -> TRUE (recetaExistsActivo), si es 0 -> FALSE
            }
        }
    }


//------ MÉTODO PARA COMPROBAR SI UN PRODUCTO ESTÁ ACTIVO Y EXISTE ------//

    public boolean productoExistsActivo(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(CHECK_PRODUCTO_ACTIVO_SQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();                           // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;  // Si el valor de COUNT es 1 -> TRUE (productoExistsActivo), si es 0 -> FALSE
            }
        }
    }


//------ MÉTODO PARA COMPROBAR SI UN DETALLE RECETA YA EXISTE ------//

    public boolean productoRecetaExists(int recetaId, int productoId) throws SQLException {

        try(Connection con = Db.getConnection();
            PreparedStatement ps = con.prepareStatement(CHECK_DUPLICADO_SQL)){

            ps.setInt(1,recetaId);
            ps.setInt(2,productoId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();                           // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;  // Si el valor de COUNT es 1 -> TRUE (productoRecetaExists), si es 0 -> FALSE
            }
        }
    }


//------ MÉTODO PARA OBTENER LOS DETALLES DE UNA RECETA POR SU ID ------//

    public List<DetalleReceta> findByRecetaId(int recetaId) throws SQLException {

        // Devuelve una lista con todos los detalleReceta de una receta de la tabla.
        // Nunca devuelve null; si no hay detalleReceta, devuelve lista vacía.
        List<DetalleReceta> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_RECETA_ID)) {

            ps.setInt(1, recetaId);     // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto detalleReceta.
                    lista.add(mapRow(rs));  // Añadimos el objeto detalleReceta a la lista.
                }
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA OBTENER LAS RECETAS QUE CONTIENEN UN PRODUCTO POR SU ID ------//

    public List<DetalleReceta> findByProductoId(int productoId) throws SQLException {

        // Devuelve una lista con todas las recetas que usen un producto
        // Nunca devuelve null; si no hay detalleReceta, devuelve lista vacía.
        List<DetalleReceta> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_PRODUCTO_ID)) {

            ps.setInt(1, productoId);     // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto detalleReceta.
                    lista.add(mapRow(rs));  // Añadimos el objeto detalleReceta a la lista.
                }
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA ACTUALIZAR LA CANTIDAD DE UN REGISTRO ------//

    public int updateCantidad(DetalleReceta dr) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setBigDecimal(1, dr.getCantidad());
            ps.setInt(2, dr.getRecetaId());
            ps.setInt(3, dr.getProductoId());

            return ps.executeUpdate(); // Devuelve el número de filas modificadas, el resultado es 0 cuando el ID compuesto
        }                              // no es encontrado en la base de datos, no debería ser mayor de 1 porque
    }                                  // el ID compuesto no se repite en la base de datos, solo se modifica una fila.


//------ MÉTODO PARA ELIMINAR UN REGISTRO ------//

    public int delete(int recetaId, int productoId) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, recetaId);
            ps.setInt(2, productoId);

            return ps.executeUpdate();   // Devuelve el número de filas afectadas = 1
        }
    }


//------ MÉTODO PARA ELIMINAR UN REGISTRO AL DAR DE BAJA UN PRODUCTO------//

    public int deleteProducto(int productoId) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_PRODUCTO_SQL)) {

            ps.setInt(1, productoId);

            return ps.executeUpdate();   // Devuelve el número de filas afectadas = 1
        }
    }


//------ MAPEO DE DETALLE RECETA ------//

    private DetalleReceta mapRow(ResultSet rs) throws SQLException {

        // Guardar como objeto DetalleReceta cada uno de los DetalleReceta de la base de datos
        DetalleReceta dr = new DetalleReceta();

        dr.setRecetaId(rs.getInt("receta_id"));
        dr.setProductoId(rs.getInt("producto_id"));
        dr.setCantidad(rs.getBigDecimal("cantidad"));
        dr.setRecetaNombre(rs.getString("receta_nombre"));
        dr.setProductoNombre(rs.getString("producto_nombre"));
        dr.setPrecioProducto(rs.getBigDecimal("precio"));

        return dr;
    }
}//ENDCLASS

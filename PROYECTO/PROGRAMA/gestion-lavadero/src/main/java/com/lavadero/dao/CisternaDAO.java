package com.lavadero.dao;

import com.lavadero.db.Db;
import com.lavadero.enums.EstadoGeneral;
import com.lavadero.model.Cisterna;
import com.lavadero.model.Cliente;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CisternaDAO {

//------ CONSULTAS SQL ------//

    // Consulta SQL BASE para todas las consultas de cisternas y así incluir el nombre del cliente asociado
    private static final String BASE_SELECT_CISTERNA = """
            SELECT c.*, cl.nombre AS cliente_nombre
            FROM cisternas c
            JOIN clientes cl ON c.cliente_id = cl.id
            """;

    // Consulta SQL para insertar una cisterna, el cliente asociado ha de existir y estar activo,
    // la matrícula no ha de existir (métodos de abajo).
    private static final String INSERT_SQL = """
            INSERT INTO cisternas (matricula, capacidad_litros, material, cliente_id)
            VALUES (?, ?, ?, ?)
            RETURNING id, fecha_alta, estado
            """;
            // Para insertar el clienteId crearemos un buscador de clientes activos, al seleccionar el cliente de la tabla (java fx) obtendremos su id

    // Consulta SQL para comprobar si existe una cisterna con esa matrícula
    private static final String CHECK_MATRICULA_SQL =
            "SELECT COUNT(*) FROM cisternas WHERE matricula ILIKE ?";
            // ILIKE -> no distingue de mayúsculas y minúsculas

    // Consulta SQL para comprobar que el cliente existe y está ACTIVO mediante Id Cisterna
    private static final String CHECK_CLIENTE_ACTIVO_SQL = """
            SELECT COUNT(*)
            FROM cisternas c
            JOIN clientes cl ON c.cliente_id = cl.id
            WHERE c.id = ? AND cl.estado = 'ACTIVO'
            """;

    // Consulta SQL para comprobar si una cisterna es 'BAJA' por su Id
    private static final String CHECK_BAJA_SQL = """
            SELECT COUNT(*)
            FROM cisternas
            WHERE estado = 'BAJA' and id = ?
            """;

    // Consulta SQL para obtener todas las cisternas ordenadas por id.
    // Incluyendo el nombre del cliente asociado
    private static final String SELECT_ALL_SQL =
            BASE_SELECT_CISTERNA + """
            ORDER BY c.id
            """;

    // Consulta SQL para obtener todas las cisternas "ACTIVO" ordenados por id.
    // Incluyendo el nombre del cliente asociado
    private static final String SELECT_ACTIVO_SQL =
            BASE_SELECT_CISTERNA + """
            WHERE c.estado = 'ACTIVO'
            ORDER BY c.id
            """;

    // Consulta SQL para obtener todas las cisternas "BAJA" ordenados por id.
    // Incluyendo el nombre del cliente asociado
    private static final String SELECT_BAJA_SQL =
            BASE_SELECT_CISTERNA + """
            WHERE c.estado = 'BAJA'
            ORDER BY c.id
            """;

    // Consulta SQL para buscar una cisterna por su ID.
    // Incluyendo el nombre del cliente asociado
    private static final String SELECT_BY_ID_SQL =
            BASE_SELECT_CISTERNA + """
            WHERE c.id = ?
            """;

    // Consulta SQL para obtener el cliente_id mediante el ID de la cisterna.
    private static final String SELECT_CLIENTE_ID_BY_ID_CISTERNA_SQL =
            "SELECT cliente_id FROM cisternas WHERE id = ? ";


    // Consulta SQL para actualizar una cisterna por su ID, el cliente asociado ha de existir y estar activo,
    // la matrícula no ha de existir
    private static final String UPDATE_BY_ID_SQL = """
            UPDATE cisternas
            SET matricula = ?, capacidad_litros = ?, material = ?, cliente_id = ?
            WHERE id = ?
            """;

    // Consulta SQL para buscar cisternas por su matrícula
    // Incluyendo el nombre del cliente asociado
    private static final String SEARCH_SQL =
            BASE_SELECT_CISTERNA + """
            WHERE c.matricula ILIKE ?
            ORDER BY c.id
            """;
    //ILIKE -> no distingue de mayúsculas y minúsculas

    // Consulta SQL para obtener las cisternas de un cliente mediante el ID del cliente
    // Incluyendo el nombre del cliente asociado
    private static final String SELECT_BY_CLIENTE_ID_SQL =
            BASE_SELECT_CISTERNA + """
            WHERE c.cliente_id = ?
            ORDER BY c.id
            """;

    // Consulta SQL para buscar cisternas entre fechas de alta
    private static final String SEARCH_BY_FECHA_SQL =
            BASE_SELECT_CISTERNA + """
            WHERE c.fecha_alta >= ? AND c.fecha_alta <= ?
            ORDER BY fecha_alta
            """;

    // Consulta SQL para dar de baja una cisterna
    private static final String SOFT_DELETE_SQL =
            "UPDATE cisternas SET estado = 'BAJA' WHERE id = ?";

    // Consulta SQL para dar de alta (ACTIVO) una cisterna
    private static final String ACTIVATE_SQL =
            "UPDATE cisternas SET estado = 'ACTIVO' WHERE id = ?";

    // Consulta SQL para eliminar una cisterna, siempre y cuando no tenga lavados asociados (método de abajo)
    private static final String DELETE_SQL =
            "DELETE FROM cisternas WHERE id = ?";

    // Consulta SQL para saber si una cisterna tiene lavados asociados
    private static final String CHECK_LAVADOS_SQL =
            "SELECT COUNT(*) FROM lavados WHERE cisterna_id = ?";


/*-----------------------------
    LEE datos → executeQuery()
    MODIFICA datos → executeUpdate()
    SELECT  → executeQuery
    INSERT  → executeUpdate
    UPDATE  → executeUpdate
    DELETE  → executeUpdate
    -------------------------------*/


//------ MÉTODO PARA INSERTAR UNA CISTERNA ------//

    public void insert(Cisterna c) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            // Después de hacer el insert se le pide a JDBC que nos devuelva la clave primaria generada automáticamente

            ps.setString(1, c.getMatricula());
            ps.setDouble(2, c.getCapacidadLitros());
            ps.setString(3, c.getMaterial());
            ps.setInt(4, c.getClienteId());

            // Recuperar el ID generado por la Base de Datos, la Fecha de alta y el Estado
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c.setId(rs.getInt(1)); // Lo guardamos en el objeto Cisterna
                    c.setFechaAlta(rs.getTimestamp("fecha_alta").toLocalDateTime());
                    c.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));
                }
            }
        }
    }


//------ MÉTODO PARA COMPROBAR SI UNA MATRÍCULA YA EXISTE------//

    public boolean matriculaExists(String matricula) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(CHECK_MATRICULA_SQL)) {

            ps.setString(1, matricula);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();          // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;
                // Si el valor de la primera fila y columna (resultado de COUNT) es mayor que 0, en este caso
                // como máximo sería 1, significa que se ha encontrado una matrícula igual y devuelve TRUE, si el resultado
                // de COUNT es 0, no se ha encontrado una matrícula igual, devuelve FALSE
            }
        }
    }


//------ MÉTODO PARA COMPROBAR SI UNA CISTERNA ES 'BAJA' POR SU ID ------//

    public boolean findCisternaBajaById(int id) throws SQLException {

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


//------ MÉTODO PARA COMPROBAR SI UN CLIENTE ESTÁ ACTIVO Y EXISTE MEDIANTE ID CISTERNA ------//

    public boolean clienteExistsActivoByIdCisterna(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement psCheck = con.prepareStatement(CHECK_CLIENTE_ACTIVO_SQL)) {

            // Comprobar que el cliente existe y está ACTIVO
            psCheck.setInt(1, id);

            try (ResultSet rs = psCheck.executeQuery()) {
                rs.next();                           // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;  // Si el valor de COUNT es 1 -> TRUE (clienteExistsActivo), si es 0 -> FALSE
            }
        }
    }


//------ MÉTODO PARA LISTAR TODAS LAS CISTERNAS ------//

    public List<Cisterna> findAll() throws SQLException {

        // Devuelve una lista con todas las cisternas de la tabla.
        // Nunca devuelve null; si no hay cisternas, devuelve lista vacía.
        List<Cisterna> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Cisterna.
                lista.add(mapRow(rs)); // Añadimos el objeto Cisterna a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LAS CISTERNAS ACTIVOS ------//

    public List<Cisterna> findAllActivo() throws SQLException {

        // Devuelve una lista con todas las cisternas activos de la tabla.
        // Nunca devuelve null; si no hay Cisternas, devuelve lista vacía.
        List<Cisterna> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ACTIVO_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Cisterna.
                lista.add(mapRow(rs));  // Añadimos el objeto Cisterna a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS CISTERNAS BAJA ------//

    public List<Cisterna> findAllBaja() throws SQLException {

        // Devuelve una lista con todas las cisternas baja de la tabla.
        // Nunca devuelve null; si no hay Cisternas, devuelve lista vacía.
        List<Cisterna> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BAJA_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Cisterna.
                lista.add(mapRow(rs));  // Añadimos el objeto Cisterna a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA BUSCAR CISTERNA POR ID ------//

    public Cisterna findById(int id) throws SQLException {

        // Devuelve la cisterna cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id); // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    // Si rs.next() = true → hay fila. Avanzamos a ella y leemos sus columnas.
                    return mapRow(rs);  // Obtenemos el objeto Cisterna mediante el método mapRow
                }
                return null;  // Si no hay resultado, devolvemos null para indicar "no encontrada".
            }
        }
    }


//------ MÉTODO PARA OBTENER EL ID_CLIENTE MEDIANTE EL ID DE LA CISTERNA ------//

    public int findClienteIdByCisternaId(int id) throws SQLException{

        // Devuelve la cisterna cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_CLIENTE_ID_BY_ID_CISTERNA_SQL)) {

            ps.setInt(1, id); // Asignamos el id al parámetro ?

            return ps.executeUpdate();
        }
    }

//------ MÉTODO PARA ACTUALIZAR UNA CISTERNA ------//

    public int update(Cisterna c) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_BY_ID_SQL)) {

            ps.setString(1, c.getMatricula());
            ps.setDouble(2, c.getCapacidadLitros());
            ps.setString(3, c.getMaterial());
            ps.setInt(4, c.getClienteId());
            ps.setInt(5, c.getId());

            return ps.executeUpdate(); // Devuelve el número de filas modificadas, el resultado es 0 cuando el ID no
        }                              // es encontrado en la base de datos, no debería ser mayor de 1 porque
    }                                  // el ID no se repite en la base de datos, solo se modifica una fila.


//------ MÉTODO PARA BUSCAR UNA CISTERNA POR SU MATRÍCULA------//

    public List<Cisterna> searchByMatricula(String filtro) throws SQLException {

        String patron = "%" + filtro + "%";      // Cualquier texto que contenga "el valor de filtro" en cualquier posición
        List<Cisterna> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_SQL)) {

            ps.setString(1, patron); // Asignar patrón al parámetro 1 (matrícula)

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Cisterna.
                    lista.add(mapRow(rs));  // Añadimos el objeto Cisterna a la lista.
                }
            }
        }
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA LISTAR LAS CISTERNAS DE UN CLIENTE ------//

    public List<Cisterna> findByClienteId(int clienteId) throws SQLException {

        // Devuelve una lista con todas las Cisternas de la tabla.
        // Nunca devuelve null; si no hay Cisternas, devuelve lista vacía.
        List<Cisterna> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_CLIENTE_ID_SQL)) {

            ps.setInt(1, clienteId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Cisterna.
                    lista.add(mapRow(rs)); // Añadimos el objeto Cisterna a la lista.
                }
            }
        }
        return lista; // Devolvemos la lista completa.
    }


//------ MÉTODO PARA BUSCAR UNA CISTERNA POR RANGO DE FECHAS DE ALTA ------//

    public List<Cisterna> searchByDate(LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {

        List<Cisterna> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_BY_FECHA_SQL)) {

            ps.setTimestamp(1, Timestamp.valueOf(fechaInicio.atStartOfDay())); // Asignar fecha Inicio
            ps.setTimestamp(2, Timestamp.valueOf(fechaFin.plusDays(1).atStartOfDay())); // Asignar fecha final

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Cisterna.
                    lista.add(mapRow(rs));  // Añadimos el objeto Cisterna a la lista.
                }
            }
        }
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA DAR DE BAJA UNA CISTERNA ------//

    public int softDelete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SOFT_DELETE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();  // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA DAR DE ALTA UNA CISTERNA------//

    public int activar(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(ACTIVATE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();  // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA ELIMINAR UNA CISTERNA (cuando no tenga lavados asociados) ------//

    public int delete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement psCheck = con.prepareStatement(CHECK_LAVADOS_SQL)) {

            psCheck.setInt(1, id);

            try (ResultSet rs = psCheck.executeQuery()) {
                rs.next();                             // Pasar el cursor de la primera fila para analizarla
                int count = rs.getInt(1);   // Obtener el valor de la primera columna de la fila actual, es decir el valor de la consulta

                if (count > 0) {        // Tiene lavados asociadas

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


//------ MAPEO DE CISTERNA ------//

    private Cisterna mapRow(ResultSet rs) throws SQLException {

        // Guardar como objeto Cisterna cada una de las Cisternas de la base de datos
        Cisterna c = new Cisterna();

        c.setId(rs.getInt("id"));
        c.setMatricula(rs.getString("matricula"));
        c.setCapacidadLitros(rs.getDouble("capacidad_litros"));
        c.setMaterial(rs.getString("material"));
        c.setFechaAlta(rs.getTimestamp("fecha_alta").toLocalDateTime());
        c.setEstado(EstadoGeneral.valueOf(rs.getString("estado"))); // Obtenemos el valor de estado: ACTIVO o BAJA
        c.setClienteId(rs.getInt("cliente_id"));
        c.setClienteNombre(rs.getString("cliente_nombre"));

        return c;
    }
}//ENDCLASS
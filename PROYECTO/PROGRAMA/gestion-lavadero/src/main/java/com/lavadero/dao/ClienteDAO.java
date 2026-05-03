package com.lavadero.dao;

import com.lavadero.db.Db;
import com.lavadero.enums.EstadoGeneral;
import com.lavadero.model.Cliente;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

//------ CONSULTAS SQL ------//

    // Consulta SQL para insertar un cliente.
    private static final String INSERT_SQL = """
            INSERT INTO clientes (nombre, dni_cif, email, telefono, direccion)
            VALUES (?, ?, ?, ?, ?)
            RETURNING id, fecha_alta, estado
            """;

    // Consulta SQL para comprobar si un cliente es 'BAJA' por su Id
    private static final String CHECK_BAJA_SQL = """
            SELECT COUNT(*)
            FROM clientes
            WHERE estado = 'BAJA' and id = ?
            """;

    // Consulta SQL para comprobar si existe un cliente con ese dni_cif
    private static final String CHECK_DNI_CIF_SQL =
            "SELECT COUNT(*) FROM clientes WHERE dni_cif ILIKE ?";
            // ILIKE -> no distingue de mayúsculas y minúsculas

    // Consulta SQL para obtener todos los clientes ordenados por id.
    private static final String SELECT_ALL_SQL =
            "SELECT * FROM clientes ORDER BY id";

    // Consulta SQL para obtener todos los clientes "ACTIVO" ordenados por nombre.
    private static final String SELECT_ACTIVO_SQL = """
            SELECT *
            FROM clientes
            WHERE estado = 'ACTIVO'
            ORDER BY nombre
            """;

    // Consulta SQL para obtener todos los clientes "BAJA" ordenados por nombre.
    private static final String SELECT_BAJA_SQL = """
            SELECT *
            FROM clientes
            WHERE estado = 'BAJA'
            ORDER BY nombre
            """;

    // Consulta SQL para buscar un cliente por su ID.
    private static final String SELECT_BY_ID_SQL =
            "SELECT * FROM clientes WHERE id = ?";

    // Consulta SQL para actualizar un cliente por su ID
    private static final String UPDATE_BY_ID_SQL = """
            UPDATE clientes
            SET nombre = ?, dni_cif = ?, email = ?, telefono = ?, direccion = ?
            WHERE id = ?
            """;

    // Consulta SQL para buscar clientes por su nombre, dni_cif, email, telefono, direccion
    private static final String SEARCH_TEXT_SQL = """
            SELECT *
            FROM clientes
            WHERE nombre ILIKE ?
               OR dni_cif ILIKE ?
               OR email ILIKE ?
               OR telefono ILIKE ?
               OR direccion ILIKE ?
            ORDER BY id
            """;
            //ILIKE -> no distingue de mayúsculas y minúsculas

    // Consulta SQL para buscar clientes "ACTIVO" por su nombre o dni_cif
    // Esta consulta la utilizaremos para la tabla Cisterna al buscar clienteId.
    private static final String SEARCH_ACTIVO_SQL = """
            SELECT *
            FROM clientes
            WHERE estado = 'ACTIVO'
            AND (nombre ILIKE ? OR dni_cif ILIKE ?)
            ORDER BY nombre
            """;

    // Consulta SQL para buscar clientes por su nombre
    private static final String SEARCH_BY_NAME_SQL = """
            SELECT *
            FROM clientes
            WHERE nombre ILIKE ?
            ORDER BY nombre
            """;

    // Consulta SQL para buscar clientes entre fechas de alta
    private static final String SEARCH_BY_FECHA_SQL =
            "SELECT * FROM clientes " +
            "WHERE fecha_alta >= ? AND fecha_alta <= ? " +
            "ORDER BY fecha_alta ";

    // Consulta para SQL dar de baja (BAJA) un cliente
    private static final String SOFT_DELETE_SQL =
            "UPDATE clientes SET estado = 'BAJA' WHERE id = ?";

    // Consulta SQL para dar de alta (ACTIVO) un cliente
    private static final String ACTIVATE_SQL =
            "UPDATE clientes SET estado = 'ACTIVO' WHERE id = ?";

    // Consulta SQL para eliminar un cliente, siempre y cuando no tenga cisternas asociadas (método de abajo)
    private static final String DELETE_SQL =
            "DELETE FROM clientes WHERE id = ?";

    // Consulta SQL para saber si un cliente tiene cisternas asociadas cisternas
    private static final String CHECK_CISTERNAS_SQL =
            "SELECT COUNT(*) FROM cisternas WHERE cliente_id = ?";

    /*-----------------------------
    LEE datos → executeQuery()
    MODIFICA datos → executeUpdate()
    SELECT  → executeQuery
    INSERT  → executeUpdate
    UPDATE  → executeUpdate
    DELETE  → executeUpdate
    -------------------------------*/

//------ MÉTODO PARA INSERTAR UN CLIENTE ------//

    public void insert(Cliente c) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(INSERT_SQL)) {
            // Después de hacer el insert se le pide a JDBC que nos devuelva la clave primaria generada automáticamente

            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDniCif());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getDireccion());

            // Recuperar el ID generado por la Base de Datos, la Fecha de alta y el Estado
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int idGenerado = rs.getInt(1);
                    c.setId(idGenerado);  // Lo guardamos en el objeto Cliente
                    c.setFechaAlta(rs.getTimestamp("fecha_alta").toLocalDateTime());
                    c.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));
                }
            }
        }
    }

//------ MÉTODO PARA COMPROBAR SI UN CLIENTE ES 'BAJA' POR SU ID ------//

    public boolean findClienteBajaById(int id) throws SQLException {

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


//------ MÉTODO PARA COMPROBAR SI UN DNI_CIF YA EXISTE------//

    public boolean dniCifExists(String dni_cif) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(CHECK_DNI_CIF_SQL)) {

            ps.setString(1, dni_cif);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();                              // Pasar el cursor de la primera fila para analizarla
                return rs.getInt(1) > 0;
                // Si el valor de la primera fila y columna (resultado de COUNT) es mayor que 0, en este caso
                // como máximo sería 1, significa que se ha encontrado un dni_cif igual y devuelve TRUE, si el resultado
                // de COUNT es 0, no se ha encontrado un dni_cif igual, devuelve FALSE
            }
        }
    }


//------ MÉTODO PARA LISTAR TODOS LOS CLIENTES ------//

    public List<Cliente> findAll() throws SQLException {

        // Devuelve una lista con todos los clientes de la tabla.
        // Nunca devuelve null; si no hay Clientes, devuelve lista vacía.
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Cliente.
                lista.add(mapRow(rs));  // Añadimos el objeto Cliente a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS CLIENTES ACTIVOS ------//

    public List<Cliente> findAllActivo() throws SQLException {

        // Devuelve una lista con todos los clientes activos de la tabla.
        // Nunca devuelve null; si no hay Clientes, devuelve lista vacía.
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ACTIVO_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Cliente.
                lista.add(mapRow(rs));  // Añadimos el objeto Cliente a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR LOS CLIENTES BAJA ------//

    public List<Cliente> findAllBaja() throws SQLException {

        // Devuelve una lista con todos los clientes baja de la tabla.
        // Nunca devuelve null; si no hay Clientes, devuelve lista vacía.
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BAJA_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Si rs.next() = true → hay fila.
                // Iteramos por cada fila del ResultSet.
                // Cada fila se convierte en un objeto Cliente.
                lista.add(mapRow(rs));  // Añadimos el objeto Cliente a la lista.
            }
        }
        return lista;  // Devolvemos la lista completa.
    }


//------ MÉTODO PARA LISTAR UN CLIENTE POR SU ID------//

    public Cliente findById(int id) throws SQLException {

        // Devuelve el Cliente cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id);  // Asignamos el id al parámetro ?

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Si rs.next() = true → hay fila. Avanzamos a ella y leemos sus columnas.
                    return mapRow(rs); // Obtenemos el objeto Cliente mediante el método mapRow
                }
                return null;  // Si no hay resultado, devolvemos null para indicar "no encontrado".
            }
        }
    }


//------ MÉTODO PARA ACTUALIZAR UN CLIENTE ------//

    public int update(Cliente c) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_BY_ID_SQL)) {

            ps.setString(1, c.getNombre());
            ps.setString(2, c.getDniCif());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getDireccion());
            ps.setInt(6, c.getId());

            return ps.executeUpdate(); // Devuelve el número de filas modificadas, el resultado es 0 cuando el ID no
        }                              // es encontrado en la base de datos, no debería ser mayor de 1 porque
    }                                  // el ID no se repite en la base de datos, solo se modifica una fila.


//------ MÉTODO PARA BUSCAR UN CLIENTE POR SU NOMBRE, DNI_CIF, EMAIL, TELÉFONO O DIRECCIÓN ------//

    public List<Cliente> searchByText(String filtro) throws SQLException {

        String patron = "%" + filtro + "%";      // Cualquier texto que contenga "el valor de filtro" en cualquier posición
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_TEXT_SQL)) {

            ps.setString(1, patron); // Asignar patrón al parámetro 1 (nombre)
            ps.setString(2, patron); // Asignar patrón al parámetro 2 (dni_cif)
            ps.setString(3, patron); // Asignar patrón al parámetro 3 (email)
            ps.setString(4, patron); // Asignar patrón al parámetro 4 (telefono)
            ps.setString(5, patron); // Asignar patrón al parámetro 5 (direccion)

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Cliente.
                    lista.add(mapRow(rs));  // Añadimos el objeto Cliente a la lista.
                }
            }
        }
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA BUSCAR UN CLIENTE ACTIVO POR SU NOMBRE O DNI_CIF------//

    public List<Cliente> searchActivoByNameDni_cif(String filtro) throws SQLException {

        String patron = "%" + filtro + "%";      // Cualquier texto que contenga "el valor de filtro" en cualquier posición
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_ACTIVO_SQL)) {

            ps.setString(1, patron); // Asignar patrón al parámetro 1 (nombre)
            ps.setString(2, patron); // Asignar patrón al parámetro 2 (dni_cif)

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Cliente.
                    lista.add(mapRow(rs));  // Añadimos el objeto Cliente a la lista.
                }
            }
        }
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA BUSCAR UN CLIENTE POR SU NOMBRE ------//

    public List<Cliente> searchByName(String filtro) throws SQLException {

        String patron = "%" + filtro + "%";      // Cualquier texto que contenga "el valor de filtro" en cualquier posición
        List<Cliente> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_BY_NAME_SQL)) {

            ps.setString(1, patron); // Asignar patrón al parámetro 1 (nombre)

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Cliente.
                    lista.add(mapRow(rs));  // Añadimos el objeto Cliente a la lista.
                }
            }
        }
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA BUSCAR UN CLIENTE POR RANGO DE FECHAS DE ALTA ------//

    public List<Cliente> searchByDate(LocalDate fechaInicio, LocalDate fechaFin) throws SQLException {

        List<Cliente> lista = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_BY_FECHA_SQL)) {

            ps.setTimestamp(1, Timestamp.valueOf(fechaInicio.atStartOfDay())); // Asignar fecha Inicio
            ps.setTimestamp(2, Timestamp.valueOf(fechaFin.plusDays(1).atStartOfDay())); // Asignar fecha final

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    // Si rs.next() = true → hay fila.
                    // Iteramos por cada fila del ResultSet.
                    // Cada fila se convierte en un objeto Cliente.
                    lista.add(mapRow(rs));  // Añadimos el objeto Cliente a la lista.
                }
            }
        }
        return lista;    // Si no hay resultado, devolverá la lista vacía para indicar "no encontrado".
    }


//------ MÉTODO PARA DAR DE BAJA A UN CLIENTE------//

    public int softDelete(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SOFT_DELETE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();  // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA DAR DE ALTA A UN CLIENTE------//

    public int activar(int id) throws SQLException {

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(ACTIVATE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();  // Devuelve el número de filas modificadas
        }
    }


//------ MÉTODO PARA ELIMINAR UN CLIENTE (cuando no tenga cisternas asociadas) ------//

    public int delete(int id) throws SQLException {

        // Comprobar si tiene cisternas asociadas
        try (Connection con = Db.getConnection();
             PreparedStatement psCheck = con.prepareStatement(CHECK_CISTERNAS_SQL)) {

            psCheck.setInt(1, id);

            try (ResultSet rs = psCheck.executeQuery()) {
                rs.next();                             // Pasar el cursor de la primera fila para analizarla
                int count = rs.getInt(1);   // Obtener el valor de la primera columna de la fila actual, es decir el valor de la consulta

                if (count > 0) {        // Tiene cisternas asociadas

                    return 0;

                }else {                 // No tiene cisternas asociadas, se elimina
                    try (PreparedStatement psDel = con.prepareStatement(DELETE_SQL)) {
                        psDel.setInt(1, id);

                        return psDel.executeUpdate(); // Devuelve el número de filas afectadas = 1
                    }
                }
            }
        }
    }


//------ MAPEO DE CLIENTE ------//

    private Cliente mapRow(ResultSet rs) throws SQLException {

        // Guardar como objeto Cliente cada uno de los Clientes de la base de datos
        Cliente c = new Cliente();

        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setDniCif(rs.getString("dni_cif"));
        c.setEmail(rs.getString("email"));
        c.setTelefono(rs.getString("telefono"));
        c.setDireccion(rs.getString("direccion"));
        c.setFechaAlta(rs.getTimestamp("fecha_alta").toLocalDateTime());
        c.setEstado(EstadoGeneral.valueOf(rs.getString("estado")));   // Obtenemos el valor de estado: ACTIVO o BAJA

        return c;
    }
}//ENDCLASS

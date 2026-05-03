package com.lavadero.test;

import com.lavadero.controller.RecetaController;
import com.lavadero.dao.*;
import com.lavadero.model.*;
import com.lavadero.db.Db;
import com.lavadero.enums.EstadoGeneral;
import com.lavadero.enums.Rol;
import com.lavadero.service.LoginService;
import com.lavadero.session.SesionUsuario;
import com.lavadero.util.PasswordUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class TestDao {
/*
// CLASE UTILIZADA PARA PRUEBAS

  public static void main(String[] args) throws SQLException {

    // Comprobar si la conexión es correcta a la base de datos
        try (Connection conn = Db.getConnection()) {
            System.out.println("✔ Conexión correcta a PostgreSQL ✔");
            System.out.println("URL usada: " + conn.getMetaData().getURL());
        } catch (Exception e) {
            System.out.println("❌ Error de conexión ❌");
            e.printStackTrace();
        }

        Scanner sc = new Scanner(System.in);

    //------CLIENTE-----//
        //insertarCliente();
        //listarCliente();
        //listarClientePorID(sc);
        //actualizarClientePorID(sc);
        //buscarClienteNombreDni_cif(sc);
        //bajaLogicaCliente(sc);
        //eliminarCliente(sc);

    //------CISTERNA-----//
        //insertarCisterna();
        //listarCisterna();
        //listarCisternaPorID(sc);
        //actualizarCisternaPorID(sc);
        //buscarCisternaMatricula(sc);
        //listarCisternaPorClienteId(sc);
        //bajaLogicaCisterna(sc);
        //eliminarCisterna(sc);

    //------PRODUCTO-----//
        //insertarProducto();
        //listarProducto();
        //listarProductoPorID(sc);
        //actualizarProductoPorID(sc);
        //buscarProductoNombre(sc);
        //bajaLogicaProducto(sc);
        //eliminarProducto(sc);

    //------RECETA-----//
        //insertarReceta();
        //listarReceta();
        //listarRecetaPorID(sc);
        //actualizarRecetaPorID(sc);
        //buscarRecetaNombre(sc);
        //bajaLogicaReceta(sc);
        //eliminarReceta(sc);

    //------DETALLE_RECETA-----//
        //insertarRegistro(sc);
        //listarDetalleRecetaPorRecetaId(sc);

    //------USUARIO-----//
        //insertarUsuario();
        //comprobarLogin();

    //------LAVADO-----//
        //insertarLavado();
        //listarLavado();

    }//ENDMAIN


//------CLIENTE-----//

    //----- Insertar un Cliente -----//
    public static void insertarCliente() {

        try {
            ClienteDAO dao = new ClienteDAO();

            // Inserción mediante nuevo objeto Cliente
            Cliente nuevo = new Cliente(
                    "Herminio Cisternas",
                    "B15633872",
                    "info@herminio.com",
                    "626599312",
                    "Polígono Industrial Pinoso"
                    //EstadoGeneral.ACTIVO
            );
            dao.insert(nuevo);

            System.out.println("✔✔ Cliente insertado correctamente ✔✔");
            System.out.println("ID generado: " + nuevo.getId());
            System.out.println(nuevo);

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque dni_cif es UNIQUE
            if ("23505".equals(e.getSQLState())) {
                System.out.println("❌❌ Error: El DNI/CIF ya existe en la base de datos ❌❌");

            } else {
                System.out.println("❌❌ Error al insertar cliente ❌❌");
                e.printStackTrace();
            }
        }
    }

    // ----- Listar todos los Clientes -----//
    public static void listarCliente(){

        try{
            ClienteDAO dao = new ClienteDAO();
            List<Cliente> list = dao.findAll();

            System.out.println("CLIENTES: " + list.size());

            if (!list.isEmpty()) {                   // Si la lista no está vacía
                list.forEach(System.out::println);   // Recorre list e imprime en consola el método toString() de cada una de los clientes
                // ES LO MISMO QUE ESTE FOR:   ->    // for (Cliente c : list) {
                                                     // System.out.println(c);} imprime toString
            } else {
                System.out.println("❌❌ No hay clientes registrados en la base de datos ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Listar Cliente por ID -----//
    public static void listarClientePorID(Scanner sc){

        try {
            System.out.print("id: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            ClienteDAO dao = new ClienteDAO();
            Cliente c = dao.findById(id);

            System.out.println(c == null ? "❌❌ No encontrado ❌❌" : c);  // if (c == null) {System.out.println("No encontrado"}
                                                                             // else {System.out.println(c)} -> imprime toString
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Actualizar Cliente por ID -----//
    public static void actualizarClientePorID(Scanner sc){

        try {
            System.out.print("id: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            ClienteDAO dao = new ClienteDAO();
            Cliente c = dao.findById(id);           // Ejecutar el método para encontrar un cliente por su ID

            if(c != null){                          // Cliente encontrado
                id = c.getId();

                System.out.println("Nombre actual: " + c.getNombre());
                System.out.println("Nombre nuevo: ");
                String nombre = sc.nextLine().trim();

                System.out.println("dni_cif actual: " + c.getDniCif());
                System.out.println("dni_cif nuevo: ");
                String dni_cif = sc.nextLine().trim();

                System.out.println("email actual: " + c.getEmail());
                System.out.println("email nuevo: ");
                String email = sc.nextLine().trim();

                System.out.println("telefono actual: " + c.getTelefono());
                System.out.println("telefono nuevo: ");
                String telefono  = sc.nextLine().trim();

                System.out.println("direccion actual: " + c.getDireccion());
                System.out.println("direccion nueva: ");
                String direccion  = sc.nextLine().trim();


                // Ejecutamos el método update y guardamos en filas el valor retornado por el método
                int filas = dao.update(new Cliente(id, nombre, dni_cif, email, telefono, direccion));

                if(filas > 0){
                    System.out.println("✔✔ Cliente con ID = " + id + " actualizado ✔✔");

                }else {
                    System.out.println("❌❌ No se actualizó ningún cliente ❌❌");
                }

            } else{
                System.out.println("❌❌ Cliente no encontrado ❌❌");
            }

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint
            if ("23505".equals(e.getSQLState())) {
                System.out.println("❌❌ Error: El DNI/CIF ya existe en la base de datos ❌❌");
            } else {
                System.out.println("❌❌ Error al actualizar cliente ❌❌");
                e.printStackTrace();
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Buscar Cliente por nombre o dni_cif -----//
    public static void buscarClienteNombreDni_cif(Scanner sc){

        String filtro;
        do {
            System.out.println("Escribe el texto a buscar");
            filtro = sc.nextLine().trim();
        }while (filtro.isEmpty());   // El programa no avanza hasta que se escribe algo

        try {
            ClienteDAO dao = new ClienteDAO();
            List<Cliente> list = dao.searchByNameDni_cif(filtro);

            if (!list.isEmpty()){                   // Si la lista no está vacía
                list.forEach(System.out::println);  // Recorre list e imprime en consola el método toString() de cada una de los clientes
                // ES LO MISMO QUE ESTE FOR:   ->   // for (Cliente c : list) {
                                                    // System.out.println(c);} imprime toString
            }  else {
                System.out.println("❌❌ Cliente no encontrado ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Dar de baja a un cliente -----//
    public static void bajaLogicaCliente(Scanner sc){

        try {
            System.out.print("Indica el id del cliente que quieres de dar baja: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            ClienteDAO dao = new ClienteDAO();
            Cliente c = dao.findById(id);           // Ejecutar el método para encontrar un cliente por su ID

            if(c != null){                          // Cliente encontrado
                // Ejecutamos el método softDelete y guardamos en filas el valor retornado por el método
                int filas = dao.softDelete(id);

                if(filas > 0){
                    System.out.println("✔✔ Cliente con ID = " + id + " y nombre = " + c.getNombre()
                            + " se ha dado de baja ✔✔");

                }else {
                    System.out.println("❌❌ No se dió de baja a ningún cliente ❌❌");
                }

            } else{
                System.out.println("❌❌ Cliente no encontrado ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Eliminar un cliente si no tiene cisternas asociadas -----//
    public static void eliminarCliente(Scanner sc){

        try {
            System.out.print("Indica el id del cliente que quieres eliminar: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            ClienteDAO dao = new ClienteDAO();
            Cliente c = dao.findById(id);           // Ejecutar el método para encontrar un cliente por su ID

            if(c != null){                          // Cliente encontrado
                // Ejecutamos el método delete y guardamos en filas el valor retornado por el método
                int filas = dao.delete(id);

                if(filas == 1){                     // Cliente eliminado, filas eliminadas = 1 en delete()
                    System.out.println("✔✔ Cliente con ID: " + id + " eliminado ✔✔");

                }else {
                    System.out.println("❌❌ No se pudo eliminar al cliente con ID: " + id + " y nombre = " + c.getNombre() +
                            " porque tiene cisternas asociadas ❌❌");
                }

            } else{
                System.out.println("❌❌ Cliente no encontrado ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//------CISTERNA-----//

    //----- Insertar una Cisterna -----//
    private static void insertarCisterna() {

        CisternaDAO dao = new CisternaDAO();
        Cisterna cisterna = new Cisterna();

        // Inserción mediante método setter
        cisterna.setMatricula("HFR-2327");
        cisterna.setCapacidadLitros(12000);
        cisterna.setMaterial("Acero inoxidable");
        cisterna.setEstado(EstadoGeneral.ACTIVO);
        cisterna.setClienteId(6);  // IMPORTANTE: usar un cliente existente y activo

        try {
            int comprobacion = dao.insert(cisterna);

            switch (comprobacion){
                case 1:
                    System.out.println("❌❌ La matrícula introducida ya existe en la base de datos ❌❌");
                    break;

                case 2:
                    System.out.println("❌❌ No se puede crear la cisterna: el cliente no existe o está de BAJA ❌❌");
                    break;

                case 3:
                    System.out.println("✔✔ Cisterna insertada correctamente ✔✔");
                    System.out.println("ID generado: " + cisterna.getId());
                    break;

                default:
                    System.out.println("❌❌ Resultado inesperado ❌❌");
            }

        } catch (Exception e) {
            System.out.println("❌❌ Error al insertar cisterna ❌❌");
            e.printStackTrace();
        }
    }

    // ----- Listar todas las Cisternas -----//
    public static void listarCisterna(){

        try{
            CisternaDAO dao = new CisternaDAO();
            List<Cisterna> list = dao.findAll();

            System.out.println("CISTERNAS: " + list.size());

            if (!list.isEmpty()) {                   // Si la lista no está vacía
                list.forEach(System.out::println);   // Recorre list e imprime en consola el método toString() de cada una de las cisternas
                // ES LO MISMO QUE ESTE FOR:   ->    // for (Cisternas c : list) {
                                                     // System.out.println(c);} imprime toString
            } else {
                System.out.println("❌❌ No hay cisternas registradas en la base de datos ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Listar Cisternas por ID -----//
    public static void listarCisternaPorID(Scanner sc){

        try {
            System.out.print("id: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            CisternaDAO dao = new CisternaDAO();
            Cisterna c = dao.findById(id);

            System.out.println(c == null ? "❌❌ No encontrada ❌❌" : c);  // if (c == null) {System.out.println("No encontrado"}
                                                                             // else {System.out.println(c)} -> imprime toString
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Actualizar Cisterna por ID -----//
    public static void actualizarCisternaPorID(Scanner sc){

        try {
            System.out.print("id: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            CisternaDAO dao = new CisternaDAO();
            Cisterna c = dao.findById(id);           // Ejecutar el método para encontrar una cisterna por su ID

            if(c != null){                          // Cisterna encontrada
                id = c.getId();

                System.out.println("Matrícula actual: " + c.getMatricula());
                System.out.println("Matrícula nueva: ");
                String matricula = sc.nextLine().trim();

                System.out.println("Capacidad litros actual: " + c.getCapacidadLitros());
                System.out.println("Capacidad litros nueva: ");
                double capacidadLitros = Double.parseDouble(sc.nextLine().trim());

                System.out.println("Material actual: " + c.getMaterial());
                System.out.println("Material nuevo: ");
                String material = sc.nextLine().trim();

                System.out.println("clienteId actual: " + c.getClienteId());
                System.out.println("clienteId nuevo: ");
                int clienteId = Integer.parseInt(sc.nextLine().trim());

                // Ejecutamos el método update y guardamos en fila el valor retornado por el método
                int filas = dao.update(new Cisterna(id, matricula, capacidadLitros, material, clienteId));

                if(filas > 0){
                    System.out.println("✔✔ Cisterna con ID = " + id + " actualizado ✔✔");

                }else {
                    System.out.println("❌❌ No se actualizó ninguna cisterna ❌❌");
                }

            } else{
                System.out.println("❌❌ Cisterna no encontrada ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Buscar Cisterna por matrícula -----//
    public static void buscarCisternaMatricula(Scanner sc){

        String filtro;
        do {
            System.out.println("Escribe el texto a buscar");
            filtro = sc.nextLine().trim();
        }while (filtro.isEmpty());          // El programa no avanza hasta que se escribe algo

        try {
            CisternaDAO dao = new CisternaDAO();
            List<Cisterna> list = dao.searchByMatricula(filtro);

            if (!list.isEmpty()){                   // Si la lista no está vacía
                list.forEach(System.out::println);  // Recorre list e imprime en consola el método toString() de cada una de las cisternas
                // ES LO MISMO QUE ESTE FOR:   ->   // for (Cisterna c : list) {
                                                    // System.out.println(c);} imprime toString
            }  else {
                System.out.println("❌❌ Cisterna no encontrada ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Listar Cisternas por clienteId -----//
    public static void listarCisternaPorClienteId(Scanner sc){

        try {
            System.out.print("Introduce el ID del cliente: ");
            int clienteId = Integer.parseInt(sc.nextLine().trim());

            // Comprobar que el cliente existe
            ClienteDAO clienteDAO = new ClienteDAO();
            Cliente cliente = clienteDAO.findById(clienteId); // Ejecutar el método y guardar el resultado en un objeto Cliente

            if (cliente != null) {   // Si el clienteId no existe salimos del método
                // Obtener cisternas del cliente
                CisternaDAO cisternaDAO = new CisternaDAO();
                List<Cisterna> list = cisternaDAO.findByClienteId(clienteId);

                System.out.println("CISTERNAS DEL CLIENTE: " + cliente.getNombre()); // Mostrar el nombre del Cliente almacenado en cliente
                System.out.println("------------------------------------");

                if (!list.isEmpty()) {   // Si la lista no está vacía, es decir hay cisternas asociadas a clienteID

                    list.forEach(System.out::println);  // Recorre list e imprime en consola el método toString() de cada una de las cisternas
                    // ES LO MISMO QUE ESTE FOR:   ->   // for (Cisterna c : list) {
                                                        // System.out.println(c);} imprime toString
                } else {
                System.out.println("❌❌ El cliente no tiene cisternas registradas ❌❌");
                }

            } else{
                System.out.println("❌❌ El cliente con ID " + clienteId + " no existe. ❌❌");
            }

        } catch (SQLException e) {
            System.out.println("❌❌ Error al consultar las cisternas ❌❌");
            e.printStackTrace();

        } catch (Exception e) {
            System.out.println("❌❌ Entrada no válida ❌❌");
        }
    }

    // ----- Dar de baja a una cisterna -----//
    public static void bajaLogicaCisterna(Scanner sc){

        try {
            System.out.print("Indica el id de la cisterna que quieres dar de baja: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            CisternaDAO dao = new CisternaDAO();
            Cisterna cisterna = dao.findById(id);   // Ejecutar el método para encontrar una cisterna por su ID

            if(cisterna != null){                   // Cisterna encontrada
                // Ejecutamos el método softDelete y guardamos en filas el valor retornado por el método
                int filas = dao.softDelete(id);

                if(filas > 0){  // Cisterna dada de baja
                    System.out.println("✔✔ Cisterna con ID = " + id + " y con matrícula = " + cisterna.getMatricula() +
                            " se ha dado de baja ✔✔");
                }else {
                    System.out.println("❌❌ No se dió de baja a ninguna cisterna ❌❌");
                }

            } else{
                System.out.println("❌❌ Cisterna no encontrada ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Eliminar una cisterna si no tiene lavados asociados -----//
    public static void eliminarCisterna(Scanner sc){

        try {
            System.out.print("Indica el id de la cisterna que quieres eliminar: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            CisternaDAO dao = new CisternaDAO();
            Cisterna cisterna = dao.findById(id);   // Ejecutar el método para encontrar una cisterna por su ID

            if(cisterna != null){                   // Cisterna encontrada
                // Ejecutamos el método delete y guardamos en filas el valor retornado por el método
                int filas = dao.delete(id);

                if(filas == 1){                     // Cisterna eliminada, filas eliminadas = 1 en delete()
                    System.out.println("✔✔ Cisterna con ID: " + id + " y con matrícula = " + cisterna.getMatricula() +
                            " eliminada ✔✔");
                }else {
                    System.out.println("❌❌ No se pudo eliminar la cisterna con ID: " + id + ", porque tiene lavados asociados ❌❌");
                }

            } else{
                System.out.println("❌❌ Cisterna no encontrada ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//------PRODUCTO-----//

    //----- Insertar un Producto -----//
    public static void insertarProducto() {

        try {
            ProductoDAO dao = new ProductoDAO();

            Producto nuevo = new Producto(
                    "Cloro",
                    new BigDecimal("0.65"),
                    "Químico gaseoso"
                    //EstadoGeneral.ACTIVO
            );
            dao.insert(nuevo);

            System.out.println("✔✔ Producto insertado correctamente ✔✔");
            System.out.println("ID generado: " + nuevo.getId());
            System.out.println(nuevo);

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque dni_cif es UNIQUE
            if ("23505".equals(e.getSQLState())) {
                System.out.println("❌❌ Error: El nombre ya existe en la base de datos ❌❌");

            } else {
                System.out.println("❌❌ Error al insertar producto ❌❌");
                e.printStackTrace();
            }
        }
    }

    // ----- Listar todos los productos -----//
    public static void listarProducto(){

        try{
            ProductoDAO dao = new ProductoDAO();
            List<Producto> list = dao.findAll();

            System.out.println("PRODUCTOS: " + list.size()); // Obtener la cantidad de productos de la base de datos

            if (!list.isEmpty()) {                   // Si la lista no está vacía
                list.forEach(System.out::println);   // Recorre list e imprime en consola el método toString() de cada una de los productos
                // ES LO MISMO QUE ESTE FOR:   ->    // for (Producto p : list) {
                                                     // System.out.println(p);} imprime toString
            } else {
                System.out.println("❌❌ No hay productos registrados en la base de datos ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Listar Productos por ID -----//
    public static void listarProductoPorID(Scanner sc){

        try {
            System.out.print("id: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            ProductoDAO dao = new ProductoDAO();
            Producto p = dao.findById(id);

            System.out.println(p == null ? "❌❌ No encontrado ❌❌" : p);  // if (c == null) {System.out.println("No encontrado"}
                                                                             // else {System.out.println(p)} -> imprime toString
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Actualizar Producto por ID -----//
    public static void actualizarProductoPorID(Scanner sc){

        try {
            System.out.print("id: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            ProductoDAO dao = new ProductoDAO();
            Producto p = dao.findById(id);           // Ejecutar el método para encontrar un producto por su ID

            if(p != null){                           // Producto encontrado
                id = p.getId();

                System.out.println("Nombre actual: " + p.getNombre());
                System.out.println("Nombre nuevo: ");
                String nombre = sc.nextLine().trim();

                System.out.println("Precio actual: " + p.getPrecio());
                System.out.println("Precio nuevo: ");
                BigDecimal precio = new BigDecimal(sc.nextLine().trim());

                System.out.println("Descripción actual: " + p.getDescripcion());
                System.out.println("Descripción nueva: ");
                String descripcion = sc.nextLine().trim();


                // Ejecutamos el método update y guardamos en fila el valor retornado por el método
                int filas = dao.update(new Producto(id, nombre, precio, descripcion));

                if(filas > 0){
                    System.out.println("✔✔ Cisterna con ID = " + id + " actualizado ✔✔");

                }else {
                    System.out.println("❌❌ No se actualizó ninguna cisterna ❌❌");
                }

            } else{
                System.out.println("❌❌ Producto no encontrado ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Buscar Producto por nombre -----//
    public static void buscarProductoNombre(Scanner sc){

        String filtro;
        do {
            System.out.println("Escribe el texto a buscar");
            filtro = sc.nextLine().trim();
        }while (filtro.isEmpty());                  // El programa no avanza hasta que se escribe algo

        try {
            ProductoDAO dao = new ProductoDAO();
            List<Producto> list = dao.searchByNombre(filtro);

            if (!list.isEmpty()){                   // Si la lista no está vacía
                list.forEach(System.out::println);  // Recorre list e imprime en consola el método toString() de cada una de los productos
                // ES LO MISMO QUE ESTE FOR:   ->   // for (Producto p : list) {
                                                    // System.out.println(p);} imprime toString
            }  else {
                System.out.println("❌❌ Producto no encontrado ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Dar de baja un producto -----//
    public static void bajaLogicaProducto(Scanner sc){

        try {
            System.out.print("Indica el id del producto que quieres de dar baja: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            ProductoDAO dao = new ProductoDAO();
            Producto p = dao.findById(id);          // Ejecutar el método para encontrar un producto por su ID

            if(p != null){                          // Producto encontrado
                // Ejecutamos el método softDelete y guardamos en filas el valor retornado por el método
                int filas = dao.softDelete(id);

                if(filas > 0){
                    System.out.println("✔✔ Producto con ID = " + id + " y nombre = " + p.getNombre()
                            + " se ha dado de baja ✔✔");

                }else {
                    System.out.println("❌❌ No se dió de baja a ningún producto ❌❌");
                }

            } else{
                System.out.println("❌❌ Producto no encontrado ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Eliminar un producto si no tiene recetas asociadas -----//
    public static void eliminarProducto(Scanner sc){

        try {
            System.out.print("Indica el id del producto que quieres eliminar: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            ProductoDAO dao = new ProductoDAO();
            Producto p = dao.findById(id);          // Ejecutar el método para encontrar un producto por su ID

            if(p != null){                          // Producto encontrado
                // Ejecutamos el método delete y guardamos en filas el valor retornado por el método
                int filas = dao.delete(id);

                if(filas == 1){                     // Producto eliminado, filas eliminadas = 1 en delete()
                    System.out.println("✔✔ Producto con ID: " + id + " eliminado ✔✔");

                }else {
                    System.out.println("❌❌ No se pudo eliminar el producto con ID: " + id + " y nombre = " + p.getNombre() +
                            " porque tiene recetas asociadas ❌❌");
                }

            } else{
                System.out.println("❌❌ Producto no encontrado ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//------RECETA-----//

    //----- Insertar una receta -----//
    public static void insertarReceta() {

        try {
            RecetaDAO dao = new RecetaDAO();

            Receta nuevo = new Receta(
                    "Fertilizante",
                    "Químico",
                    "Receta química fertilizante",
                    80,
                    EstadoGeneral.ACTIVO
            );
            dao.insert(nuevo);

            System.out.println("✔✔ Receta insertada correctamente ✔✔");
            System.out.println("ID generado: " + nuevo.getId());
            System.out.println(nuevo.toString());

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque dni_cif es UNIQUE
            if ("23505".equals(e.getSQLState())) {
                System.out.println("❌❌ Error: El nombre ya existe en la base de datos ❌❌");

            } else {
                System.out.println("❌❌ Error al insertar receta ❌❌");
                e.printStackTrace();
            }
        }
    }

    // ----- Listar todas las recetas -----//
    public static void listarReceta(){

        try{
            RecetaDAO dao = new RecetaDAO();
            List<Receta> list = dao.findAll();

            System.out.println("RECETAS: " + list.size()); // Obtener la cantidad de recetas de la base de datos

            if (!list.isEmpty()) {                   // Si la lista no está vacía
                list.forEach(System.out::println);   // Recorre list e imprime en consola el método toString() de cada una de las recetas
                // ES LO MISMO QUE ESTE FOR:   ->    // for (Receta r : list) {
                                                     // System.out.println(r);} imprime toString
            } else {
                System.out.println("❌❌ No hay recetas registradas en la base de datos ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Listar recetas por ID -----//
    public static void listarRecetaPorID(Scanner sc){

        try {
            System.out.print("id: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            RecetaDAO dao = new RecetaDAO();
            Receta r = dao.findById(id);

            System.out.println(r == null ? "❌❌ No encontrada ❌❌" : r);  // if (c == null) {System.out.println("No encontrado"}
                                                                             // else {System.out.println(p)} -> imprime toString
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Actualizar una Receta por ID -----//
    public static void actualizarRecetaPorID(Scanner sc){

        try {
            System.out.print("id: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            RecetaDAO dao = new RecetaDAO();
            Receta r = dao.findById(id);           // Ejecutar el método para encontrar una receta por su ID

            if(r != null){                         // Receta encontrada
                id = r.getId();

                System.out.println("Nombre actual: " + r.getNombre());
                System.out.println("Nombre nuevo: ");
                String nombre = sc.nextLine().trim();

                System.out.println("Tipo actual: " + r.getTipo());
                System.out.println("Tipo nuevo: ");
                String tipo = sc.nextLine().trim();

                System.out.println("Descripción actual: " + r.getDescripcion());
                System.out.println("Descripción nueva: ");
                String descripcion = sc.nextLine().trim();

                System.out.println("Tiempo actual: " + r.getTiempo());
                System.out.println("Tiempo nuevo: ");
                int tiempo  = Integer.parseInt(sc.nextLine().trim());

                // Ejecutamos el método update y guardamos en fila el valor retornado por el método
                int filas = dao.update(new Receta(id, nombre, tipo, descripcion, tiempo));

                if(filas > 0){
                    System.out.println("✔✔ Receta con ID = " + id + " actualizada ✔✔");

                }else {
                    System.out.println("❌❌ No se actualizó ninguna receta ❌❌");
                }

            } else{
                System.out.println("❌❌ Receta no encontrada ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Buscar Receta por nombre -----//
    public static void buscarRecetaNombre(Scanner sc){

        String filtro;
        do {
            System.out.println("Escribe el texto a buscar");
            filtro = sc.nextLine().trim();
        }while (filtro.isEmpty());                  // El programa no avanza hasta que se escribe algo

        try {
            RecetaDAO dao = new RecetaDAO();
            List<Receta> list = dao.searchByNombre(filtro);

            if (!list.isEmpty()){                   // Si la lista no está vacía
                list.forEach(System.out::println);  // Recorre list e imprime en consola el método toString() de cada una de las recetas
                // ES LO MISMO QUE ESTE FOR:   ->   // for (Receta r : list) {
                                                    // System.out.println(r);} imprime toString
            }  else {
                System.out.println("❌❌ Receta no encontrada ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Dar de baja una Receta -----//
    public static void bajaLogicaReceta(Scanner sc){

        try {
            System.out.print("Indica el id de la receta que quieres de dar baja: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            RecetaDAO dao = new RecetaDAO();
            Receta r = dao.findById(id);           // Ejecutar el método para encontrar una receta por su ID

            if(r != null){                          // Receta encontrada
                // Ejecutamos el método softDelete y guardamos en filas el valor retornado por el método
                int filas = dao.softDelete(id);

                if(filas > 0){
                    System.out.println("✔✔ Receta con ID = " + id + " y nombre = " + r.getNombre()
                            + " se ha dado de baja ✔✔");

                }else {
                    System.out.println("❌❌ No se dió de baja a ninguna receta ❌❌");
                }

            } else{
                System.out.println("❌❌ Receta no encontrada ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ----- Eliminar una Receta si no tiene lavados asociados -----//
    public static void eliminarReceta(Scanner sc){

        try {
            System.out.print("Indica el id de la receta que quieres eliminar: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            RecetaDAO dao = new RecetaDAO();
            Receta r = dao.findById(id);          // Ejecutar el método para encontrar una receta por su ID

            if(r != null){                        // Receta encontrada
                // Ejecutamos el método delete y guardamos en filas el valor retornado por el método
                int filas = dao.delete(id);

                if(filas == 1){                    // Receta eliminada, filas eliminadas = 1 en delete()
                    System.out.println("✔✔ Receta con ID: " + id + " eliminada ✔✔");

                }else {
                    System.out.println("❌❌ No se pudo eliminar la receta con ID: " + id + " y nombre = " + r.getNombre() +
                            " porque tiene lavados asociados ❌❌");
                }

            } else{
                System.out.println("❌❌ Receta no encontrada ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//------DETALLE_RECETA-----//

    //----- Insertar un Registro -----//
    public static void insertarRegistro(Scanner sc) {

        try {
            DetalleRecetaDAO dao = new DetalleRecetaDAO();
            boolean validar = true;
            while (validar){

                System.out.println("Receta_id = ");
                int receta_id = Integer.parseInt(sc.nextLine().trim());

                System.out.println("Producto_id = ");
                int producto_id = Integer.parseInt(sc.nextLine().trim());

                System.out.println("Cantidad = ");
                BigDecimal cantidad = new BigDecimal(sc.nextLine().trim());

                DetalleReceta nuevo = new DetalleReceta(
                        receta_id,
                        producto_id,
                        cantidad
                );

                if (!dao.recetaExistsActivo(nuevo.getRecetaId())) {
                    System.out.println("❌❌ Error: La receta no existe o no está activa ❌❌");

                } else if (!dao.productoExistsActivo(nuevo.getProductoId())) {
                    System.out.println("❌❌ Error: El producto no existe o no está activo ❌❌");

                } else {
                    validar = false;
                    dao.insert(nuevo);
                    System.out.println("✔✔ Detalle Receta insertado correctamente ✔✔");
                    System.out.println(nuevo.toString());
                }
            }

        } catch (SQLException e) {
            // 23505 -> Código de PSQLException: duplicate key value violates unique constraint, porque dni_cif es UNIQUE
            if ("23505".equals(e.getSQLState())) {
                System.out.println("❌❌ Error: El Detalle Receta ya existe en la base de datos ❌❌");

            } else {
                System.out.println("❌❌ Error al insertar Detalle Receta ❌❌");
                e.printStackTrace();
            }
        }
    }

    //----- Listar detalles de una receta mediante recetaId -----//
    public static void listarDetalleRecetaPorRecetaId(){

        try {
            DetalleRecetaDAO dao = new DetalleRecetaDAO();
            List<DetalleReceta> list = dao.findByRecetaId(2);
            // Obtenemos una lista de todos los objetos DetalleReceta que tienen un recetaId = 2

            if (!list.isEmpty()){                   // Si la lista no está vacía
                list.forEach(System.out::println);  // Recorre list e imprime en consola el método toString() de cada una de los DetalleReceta
                // ES LO MISMO QUE ESTE FOR:   ->   // for (Receta dr : list) {
                                                    // System.out.println(dr);} imprime toString

            //////////////////////////////////////////////////
                // MOSTRAR COMO QUEDARÍA POR CONSOLA TODO EL DETALLE DE UNA RECETA //
                RecetaDAO rDAO = new RecetaDAO();
                RecetaController rc = new RecetaController();

                System.out.println("Nombre: " + rDAO.findById(list.getFirst().getRecetaId()).getNombre()); // Obtener el nombre de la Receta

                list.forEach(System.out::println);  // Mostar los detalles de la receta

                System.out.println("Precio Total: " + rc.calcularCosteTotal(list) + " €"); // Obterner el precio total de la receta
            //////////////////////////////////////////////////

            }  else {
                System.out.println("❌❌ Detalles de Receta no encontrados ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//------USUARIO-----//

    //----- Insertar un Usuario -----//
    public static void insertarUsuario(){

        try {
            UsuarioDAO dao = new UsuarioDAO();
            Usuario u = new Usuario();

            u.setUsername("admin");
            u.setPassword(PasswordUtil.hashPassword("1234"));
            u.setRol(Rol.ADMIN);
            u.setEstado(EstadoGeneral.ACTIVO);

            dao.insert(u);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    //----- Comprobar el login de un usuario -----//
    public static void comprobarLogin() {

        try {

            LoginService loginService = new LoginService();

            String username = "admin";
            String password = "1234";

            // Comprobar y obtener el objeto usuario con el username y password pasado por parámetro y que esté ACTIVO
            Usuario usuario = loginService.login(username, password);

            if (usuario != null) {                       // Si se ha encontrado usuario
                List<Usuario> lista = new ArrayList<>(); // Para listar el objeto usuario con toString
                lista.add(usuario);                      // Añadir el objeto a la lista

                System.out.println("✔✔ Login correcto ✔✔");

                System.out.println("Usuario: " + usuario.getUsername());
                System.out.println("Rol: " + usuario.getRol());

                lista.forEach(System.out::println); // Listar con toString a usuario

    // GUARDAR EN LA SESIÓN AL USUARIO QUE SE ACABA DE LOGUEAR //
                SesionUsuario.setUsuario(usuario);
                Usuario usuarioLogueado = SesionUsuario.getUsuario();

                System.out.println("Sesión iniciada para: " + usuarioLogueado.getUsername());

            } else {                  // Si no se ha encontrado usuario
                System.out.println("❌❌ Usuario o contraseña incorrectos ❌❌");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    // CERRAR SESIÓN (SOLAMENTE COMO INFORMACIÓN)
        //SesionUsuario.cerrarSesion(); // usuarioLogueado = null;
    }

//------LAVADO-----//

    //----- Insertar un Lavado -----//
    public static void insertarLavado() {

        try {
            LavadoDAO dao = new LavadoDAO();
            Lavado lavado = new Lavado();

            lavado.setCisternaId(2);
            lavado.setRecetaId(4);
            lavado.setUsuarioId(1);
            lavado.setObservaciones("✔✔ Lavado realizado correctamente ✔✔");

            dao.insert(lavado);

            System.out.println("✔✔ Lavado insertado correctamente ✔✔");
            System.out.println("ID generado: " + lavado.getId());

        } catch (Exception e) {
            System.out.println("❌❌ Error al insertar producto ❌❌");
            e.printStackTrace();

        }
    }

    // ----- Listar todos los Lavados -----//
    public static void listarLavado(){

        try{
            LavadoDAO dao = new LavadoDAO();
            List<Lavado> list = dao.findAll();

            System.out.println("LAVADOS: " + list.size());

            if (!list.isEmpty()) {                   // Si la lista no está vacía
                list.forEach(System.out::println);   // Recorre list e imprime en consola el método toString() de cada uno de los lavados
                // ES LO MISMO QUE ESTE FOR:   ->    // for (Lavados l : list) {
                                                     // System.out.println(l);} imprime toString
            } else {
                System.out.println("❌❌ No hay lavados registradas en la base de datos ❌❌");
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
*/
}//ENDCLASS


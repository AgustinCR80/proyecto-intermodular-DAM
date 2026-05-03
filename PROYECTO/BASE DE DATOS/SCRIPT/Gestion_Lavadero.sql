
-- Crear tipo ENUM para borrado lógico y no borrar regististros que están relacionados con otras tablas
CREATE TYPE estado_general AS ENUM ('ACTIVO', 'BAJA');


-- CLIENTE 
CREATE TABLE IF NOT EXISTS clientes (
    id	 			INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre 			VARCHAR(100) NOT NULL,
    dni_cif 		VARCHAR(20) NOT NULL UNIQUE,
    email 			VARCHAR(150),
    telefono 		VARCHAR(20),
    direccion 		VARCHAR(200),
    fecha_alta 		TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado 			estado_general DEFAULT 'ACTIVO'
);


-- CISTERNAS
CREATE TABLE IF NOT EXISTS cisternas (
    id			 		INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    matricula 			VARCHAR(20) NOT NULL UNIQUE,
    capacidad_litros 	NUMERIC(10,2) NOT NULL CHECK (capacidad_litros > 0),
    material 			VARCHAR(50) NOT NULL,
    fecha_alta 			TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado 				estado_general DEFAULT 'ACTIVO',
    cliente_id 			INTEGER NOT NULL,
    
    CONSTRAINT fk_cisterna_cliente
        FOREIGN KEY (cliente_id)
        REFERENCES clientes (id)
        ON DELETE RESTRICT 				-- No se puede borrar un cliente si tiene cisternas asociadas
);


-- RECETAS
CREATE TABLE IF NOT EXISTS recetas (
    id				INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre 			VARCHAR(100) NOT NULL UNIQUE,
    tipo 			VARCHAR(50) NOT NULL,
    descripcion 	TEXT,
    tiempo			INTEGER NOT NULL CHECK (tiempo > 0),
    estado 			estado_general DEFAULT 'ACTIVO'
);


-- PRODUCTOS
CREATE TABLE IF NOT EXISTS productos (
    id			 	INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nombre 			VARCHAR(100) NOT NULL UNIQUE,
    precio			NUMERIC(10,2) NOT NULL CHECK (precio > 0),
    descripcion 	TEXT,
    estado 			estado_general DEFAULT 'ACTIVO'
);


-- DETALLE RECETA
CREATE TABLE IF NOT EXISTS detalle_receta (
    receta_id 		INTEGER NOT NULL,
    producto_id 	INTEGER NOT NULL,
    cantidad 		NUMERIC(10,2) NOT NULL CHECK (cantidad > 0),

    PRIMARY KEY (receta_id, producto_id),

    CONSTRAINT fk_dr_receta
        FOREIGN KEY (receta_id)
        REFERENCES recetas (id)
        ON DELETE RESTRICT,				
									-- No se puede borrar una receta o un producto si se han usando
    CONSTRAINT fk_dr_producto
        FOREIGN KEY (producto_id)
        REFERENCES productos(id)
        ON DELETE RESTRICT
);


-- USUARIOS
CREATE TABLE IF NOT EXISTS usuarios (
    id		 		INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username 		VARCHAR(50) NOT NULL UNIQUE,
    password 		VARCHAR(255) NOT NULL,
    rol 			VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN', 'OPERARIO')),
    estado 			estado_general DEFAULT 'ACTIVO'
);


-- LAVADOS
CREATE TABLE IF NOT EXISTS lavados (
    id				INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cisterna_id 	INTEGER NOT NULL,
    receta_id 		INTEGER NOT NULL,
    usuario_id 		INTEGER NOT NULL,
    fecha_inicio 	TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observaciones 	TEXT,
    
    CONSTRAINT fk_lavado_cisterna
        FOREIGN KEY (cisterna_id)
        REFERENCES cisternas(id)
        ON DELETE RESTRICT,			-- No se puede borrar una cisterna si tiene lavados
        
    CONSTRAINT fk_lavado_receta
        FOREIGN KEY (receta_id)
        REFERENCES recetas(id)
        ON DELETE RESTRICT,			-- No se puede borrar una receta si se ha usado
        
    CONSTRAINT fk_lavado_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id)
        ON DELETE RESTRICT			-- No se puede borrar un usuario si ha realizado lavados
);



select * from clientes;
SELECT * FROM CISTERNAS AS C ;
SELECT * FROM PRODUCTOS AS P ;
select * from recetas;
select * from DETALLE_RECETA;
select * from usuarios order by id;
select * from LAVADOS AS L;

UPDATE clientes SET estado = 'BAJA' WHERE id = 8;

SELECT fecha_alta FROM clientes ORDER BY fecha_alta;


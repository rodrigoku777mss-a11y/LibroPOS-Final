CREATE DATABASE IF NOT EXISTS libropos
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE libropos;

CREATE TABLE IF NOT EXISTS usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    usuario VARCHAR(60) NOT NULL UNIQUE,
    contrasena VARCHAR(120) NOT NULL,
    rol ENUM('ADMINISTRADOR', 'CAJERO') NOT NULL DEFAULT 'CAJERO',
    activo TINYINT(1) NOT NULL DEFAULT 1,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(140) NOT NULL,
    telefono VARCHAR(30),
    correo VARCHAR(120),
    activo TINYINT(1) NOT NULL DEFAULT 1,
    creado_en TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS libro (
    isbn VARCHAR(20) PRIMARY KEY,
    titulo VARCHAR(180) NOT NULL,
    autor VARCHAR(120) NOT NULL,
    editorial VARCHAR(120),
    precio DECIMAL(10, 2) NOT NULL CHECK (precio >= 0),
    existencia INT NOT NULL DEFAULT 0 CHECK (existencia >= 0),
    existencia_minima INT NOT NULL DEFAULT 2 CHECK (existencia_minima >= 0),
    activo TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS venta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    id_cliente INT NULL,
    fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    descuento DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    iva DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    metodo_pago ENUM('EFECTIVO', 'TARJETA', 'TRANSFERENCIA') NOT NULL DEFAULT 'EFECTIVO',
    estado ENUM('COMPLETADA', 'CANCELADA', 'BORRADOR') NOT NULL DEFAULT 'COMPLETADA',
    CONSTRAINT fk_venta_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_venta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT NOT NULL,
    isbn VARCHAR(20) NOT NULL,
    titulo_libro VARCHAR(180) NOT NULL,
    cantidad INT NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10, 2) NOT NULL CHECK (precio_unitario >= 0),
    importe DECIMAL(10, 2) NOT NULL CHECK (importe >= 0),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta) REFERENCES venta(id) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_libro FOREIGN KEY (isbn) REFERENCES libro(isbn)
) ENGINE=InnoDB;


INSERT INTO usuario (nombre, usuario, contrasena, rol, activo) VALUES
    ('Administrador Principal', 'admin', '1234', 'ADMINISTRADOR', 1),
    ('Cajero Turno 1', 'cajero1', '1234', 'CAJERO', 1)
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

INSERT INTO cliente (nombre, telefono, correo, activo) VALUES
    ('Carlos Mendoza', '9991234567', 'carlos.mendoza@ejemplo.com', 1),
    ('María López', '9992345678', 'maria.lopez@ejemplo.com', 1),
    ('Daniela Fernandez', '9993456789', 'daniela.fernandez@ejemplo.com', 1);

INSERT INTO libro (isbn, titulo, autor, editorial, precio, existencia, existencia_minima, activo) VALUES
    ('9786070750011', 'Cien años de soledad', 'Gabriel García Márquez', 'Diana', 320.00, 8, 2, 1),
    ('9788498382662', 'Clean Code', 'Robert C. Martin', 'Anaya Multimedia', 650.00, 6, 2, 1),
    ('9786073193214', 'El principito', 'Antoine de Saint-Exupéry', 'Salamandra', 180.00, 15, 3, 1)
ON DUPLICATE KEY UPDATE
    titulo = VALUES(titulo),
    autor = VALUES(autor),
    editorial = VALUES(editorial),
    precio = VALUES(precio);




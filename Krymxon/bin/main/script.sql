-- ================================================================
-- SCRIPT SQL — IGNIS GESTOR
-- Concesionario de vehículos deportivos de alta gama
-- ================================================================

DROP DATABASE IF EXISTS ignis_gestor;
CREATE DATABASE ignis_gestor
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE ignis_gestor;

-- ================================================================
-- TABLAS
-- ================================================================

CREATE TABLE Usuarios (
    id_usuario         INT AUTO_INCREMENT PRIMARY KEY,
    nombre             VARCHAR(100) NOT NULL,
    apellidos          VARCHAR(100) NOT NULL DEFAULT '',
    email              VARCHAR(150) NOT NULL UNIQUE,
    telefono           VARCHAR(15),
    dni                VARCHAR(9)   UNIQUE,
    username           VARCHAR(50)  NOT NULL UNIQUE,
    password_hash      VARCHAR(255) NOT NULL,
    rol                ENUM('Administrador','Empleado','Cliente') NOT NULL DEFAULT 'Cliente',
    activo             BOOLEAN DEFAULT FALSE,
    intentos_fallidos  TINYINT UNSIGNED DEFAULT 0,
    bloqueado          BOOLEAN DEFAULT FALSE,
    fecha_registro     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso      TIMESTAMP NULL,
    INDEX idx_username (username),
    INDEX idx_email    (email),
    INDEX idx_rol      (rol)
) ENGINE=InnoDB;

CREATE TABLE Vehiculos (
    id_vehiculo        INT AUTO_INCREMENT PRIMARY KEY,
    matricula          CHAR(7)      UNIQUE,
    marca              VARCHAR(35)  NOT NULL,
    modelo             VARCHAR(50)  NOT NULL,
    anio               YEAR         NOT NULL,
    color              VARCHAR(30),
    kilometros         INT UNSIGNED DEFAULT 0,
    num_puertas        TINYINT UNSIGNED DEFAULT 2,
    tipo_combustible   ENUM('Gasolina','Diésel','Híbrido','Eléctrico') NOT NULL DEFAULT 'Gasolina',
    traccion           ENUM('Delantera','Trasera','4x4') DEFAULT 'Trasera',
    potencia_cv        INT UNSIGNED,
    aceleracion_0_100  DECIMAL(4,1),
    precio             DECIMAL(10,2) NOT NULL,
    estado             ENUM('Nuevo','Seminuevo','Ocasión') NOT NULL DEFAULT 'Nuevo',
    disponibilidad     ENUM('Disponible','Reservado','Vendido') DEFAULT 'Disponible',
    descripcion        TEXT,
    imagen_url         VARCHAR(255),
    destacado          BOOLEAN DEFAULT FALSE,
    fecha_entrada      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_marca          (marca),
    INDEX idx_disponibilidad (disponibilidad),
    INDEX idx_precio         (precio),
    INDEX idx_destacado      (destacado)
) ENGINE=InnoDB;

CREATE TABLE Reservas (
    id_reserva       INT AUTO_INCREMENT PRIMARY KEY,
    id_vehiculo      INT NOT NULL,
    id_cliente       INT NOT NULL,
    fecha_reserva    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    fecha_expiracion DATETIME  NOT NULL,
    importe_reserva  DECIMAL(8,2) NOT NULL DEFAULT 1000.00,
    estado           ENUM('Activa','Confirmada','Cancelada') DEFAULT 'Activa',
    FOREIGN KEY (id_vehiculo) REFERENCES Vehiculos(id_vehiculo) ON DELETE CASCADE,
    FOREIGN KEY (id_cliente)  REFERENCES Usuarios(id_usuario)  ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE Ventas (
    id_venta      INT AUTO_INCREMENT PRIMARY KEY,
    id_vehiculo   INT NOT NULL,
    id_cliente    INT NOT NULL,
    id_empleado   INT NULL,
    precio_final  DECIMAL(10,2) NOT NULL,
    forma_pago    ENUM('Contado','Financiación','Transferencia') NOT NULL DEFAULT 'Contado',
    fecha_venta   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    estado        ENUM('Pendiente','Confirmada','Completada','Cancelada') DEFAULT 'Pendiente',
    FOREIGN KEY (id_vehiculo) REFERENCES Vehiculos(id_vehiculo),
    FOREIGN KEY (id_cliente)  REFERENCES Usuarios(id_usuario),
    FOREIGN KEY (id_empleado) REFERENCES Usuarios(id_usuario) ON DELETE SET NULL,
    INDEX idx_fecha  (fecha_venta),
    INDEX idx_estado (estado)
) ENGINE=InnoDB;

CREATE TABLE Favoritos (
    id_favorito    INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario     INT NOT NULL,
    id_vehiculo    INT NOT NULL,
    fecha_agregado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario)  REFERENCES Usuarios(id_usuario)  ON DELETE CASCADE,
    FOREIGN KEY (id_vehiculo) REFERENCES Vehiculos(id_vehiculo) ON DELETE CASCADE,
    UNIQUE KEY unique_favorito (id_usuario, id_vehiculo)
) ENGINE=InnoDB;

CREATE TABLE Consultas (
    id_consulta    INT AUTO_INCREMENT PRIMARY KEY,
    id_vehiculo    INT NULL,
    nombre         VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL,
    telefono       VARCHAR(15),
    mensaje        TEXT NOT NULL,
    fecha_consulta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    respondida     BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (id_vehiculo) REFERENCES Vehiculos(id_vehiculo) ON DELETE SET NULL,
    INDEX idx_respondida (respondida)
) ENGINE=InnoDB;

CREATE TABLE Auditoria (
    id             INT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    id_usuario     INT NULL,
    username       VARCHAR(50) NULL,
    accion         VARCHAR(100) NOT NULL,
    detalle        TEXT NULL,
    tabla_afectada VARCHAR(50) NULL,
    registro_id    INT NULL,
    fecha          TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_usuario) REFERENCES Usuarios(id_usuario) ON DELETE SET NULL,
    INDEX idx_fecha   (fecha),
    INDEX idx_usuario (id_usuario)
) ENGINE=InnoDB;

-- ================================================================
-- VISTAS
-- ================================================================

CREATE VIEW Vista_Vehiculos_Disponibles AS
SELECT id_vehiculo, marca, modelo, anio, color, kilometros,
       tipo_combustible, potencia_cv, aceleracion_0_100,
       precio, estado, imagen_url, destacado, descripcion
FROM Vehiculos WHERE disponibilidad = 'Disponible';

CREATE VIEW Vista_Vehiculos_Destacados AS
SELECT id_vehiculo, marca, modelo, anio, precio, imagen_url, potencia_cv
FROM Vehiculos WHERE destacado = TRUE AND disponibilidad = 'Disponible';

CREATE VIEW Vista_Ventas AS
SELECT v.id_venta, v.fecha_venta, v.precio_final, v.forma_pago, v.estado,
       vh.marca, vh.modelo, vh.anio,
       CONCAT(c.nombre,' ',c.apellidos) AS cliente,
       COALESCE(CONCAT(e.nombre,' ',e.apellidos), '—') AS empleado
FROM Ventas v
JOIN Vehiculos vh ON v.id_vehiculo = vh.id_vehiculo
JOIN Usuarios  c  ON v.id_cliente  = c.id_usuario
LEFT JOIN Usuarios e ON v.id_empleado = e.id_usuario;

CREATE VIEW Vista_Consultas_Pendientes AS
SELECT c.id_consulta, c.nombre, c.email, c.telefono, c.mensaje, c.fecha_consulta,
       COALESCE(CONCAT(v.marca,' ',v.modelo),'General') AS vehiculo
FROM Consultas c
LEFT JOIN Vehiculos v ON c.id_vehiculo = v.id_vehiculo
WHERE c.respondida = FALSE ORDER BY c.fecha_consulta ASC;

-- ================================================================
-- STORED PROCEDURES
-- ================================================================
DELIMITER //

CREATE PROCEDURE RegistrarVenta(
    IN  p_id_vehiculo INT,
    IN  p_id_cliente  INT,
    IN  p_id_empleado INT,
    IN  p_precio      DECIMAL(10,2),
    IN  p_forma_pago  VARCHAR(50),
    OUT p_id_venta    INT
)
BEGIN
    INSERT INTO Ventas (id_vehiculo, id_cliente, id_empleado, precio_final, forma_pago, estado)
    VALUES (p_id_vehiculo, p_id_cliente, p_id_empleado, p_precio, p_forma_pago, 'Confirmada');
    SET p_id_venta = LAST_INSERT_ID();
    UPDATE Vehiculos SET disponibilidad = 'Vendido' WHERE id_vehiculo = p_id_vehiculo;
END //

CREATE PROCEDURE BuscarVehiculos(
    IN p_marca       VARCHAR(35),
    IN p_precio_max  DECIMAL(10,2),
    IN p_combustible VARCHAR(20),
    IN p_estado      VARCHAR(20)
)
BEGIN
    SELECT * FROM Vehiculos
    WHERE disponibilidad = 'Disponible'
      AND (p_marca       IS NULL OR marca            = p_marca)
      AND (p_precio_max  IS NULL OR precio           <= p_precio_max)
      AND (p_combustible IS NULL OR tipo_combustible  = p_combustible)
      AND (p_estado      IS NULL OR estado            = p_estado)
    ORDER BY destacado DESC, fecha_entrada DESC;
END //

DELIMITER ;

-- ================================================================
-- TRIGGERS
-- ================================================================
DELIMITER //

CREATE TRIGGER trg_CancelarReservasAlVender
AFTER UPDATE ON Vehiculos FOR EACH ROW
BEGIN
    IF NEW.disponibilidad = 'Vendido' AND OLD.disponibilidad != 'Vendido' THEN
        UPDATE Reservas SET estado = 'Cancelada'
        WHERE id_vehiculo = NEW.id_vehiculo AND estado = 'Activa';
    END IF;
END //

CREATE TRIGGER trg_AuditoriaVehiculo_Insert
AFTER INSERT ON Vehiculos FOR EACH ROW
BEGIN
    INSERT INTO Auditoria (accion, tabla_afectada, registro_id, detalle)
    VALUES ('INSERT', 'Vehiculos', NEW.id_vehiculo,
            CONCAT('Nuevo vehículo: ', NEW.marca, ' ', NEW.modelo, ' ', NEW.anio,
                   ' | Precio: ', NEW.precio));
END //

CREATE TRIGGER trg_AuditoriaVehiculo_Delete
AFTER DELETE ON Vehiculos FOR EACH ROW
BEGIN
    INSERT INTO Auditoria (accion, tabla_afectada, registro_id, detalle)
    VALUES ('DELETE', 'Vehiculos', OLD.id_vehiculo,
            CONCAT('Eliminado: ', OLD.marca, ' ', OLD.modelo, ' (', OLD.matricula, ')'));
END //

DELIMITER ;

-- ================================================================
-- USUARIOS MYSQL POR ROL
-- ================================================================

DROP USER IF EXISTS 'ignis_cliente'@'%';
DROP USER IF EXISTS 'ignis_empleado'@'%';
DROP USER IF EXISTS 'ignis_admin'@'%';

CREATE USER 'ignis_cliente'@'%'  IDENTIFIED BY 'Cliente#Ignis2026!';
CREATE USER 'ignis_empleado'@'%' IDENTIFIED BY 'Empleado#Ignis2026!';
CREATE USER 'ignis_admin'@'%'    IDENTIFIED BY 'Admin#Ignis2026!';

-- ignis_cliente: lectura de usuarios y vehículos, registro de consultas
GRANT SELECT          ON ignis_gestor.Vehiculos  TO 'ignis_cliente'@'%';
GRANT SELECT          ON ignis_gestor.Usuarios   TO 'ignis_cliente'@'%';
GRANT INSERT          ON ignis_gestor.Consultas  TO 'ignis_cliente'@'%';
GRANT INSERT          ON ignis_gestor.Auditoria  TO 'ignis_cliente'@'%';

-- ignis_empleado: gestión completa salvo permisos de administración
GRANT SELECT, INSERT, UPDATE, DELETE ON ignis_gestor.Vehiculos  TO 'ignis_empleado'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON ignis_gestor.Consultas  TO 'ignis_empleado'@'%';
GRANT SELECT, INSERT, UPDATE         ON ignis_gestor.Ventas     TO 'ignis_empleado'@'%';
GRANT SELECT, INSERT, UPDATE         ON ignis_gestor.Reservas   TO 'ignis_empleado'@'%';
GRANT SELECT, UPDATE                 ON ignis_gestor.Usuarios   TO 'ignis_empleado'@'%';
GRANT SELECT                         ON ignis_gestor.Favoritos  TO 'ignis_empleado'@'%';
GRANT INSERT                         ON ignis_gestor.Auditoria  TO 'ignis_empleado'@'%';
GRANT EXECUTE ON PROCEDURE ignis_gestor.RegistrarVenta    TO 'ignis_empleado'@'%';
GRANT EXECUTE ON PROCEDURE ignis_gestor.BuscarVehiculos   TO 'ignis_empleado'@'%';

-- ignis_admin: acceso total
GRANT ALL PRIVILEGES ON ignis_gestor.* TO 'ignis_admin'@'%' WITH GRANT OPTION;

FLUSH PRIVILEGES;

-- ================================================================
-- DATOS INICIALES
--
-- Las contraseñas usan el prefijo PLAINTEXT: para el primer arranque.
-- En el PRIMER login la app verifica la contraseña, genera el hash
-- BCrypt (12 rondas) y actualiza la BD automáticamente.
--
--  samuel   → admin#2026!        (Administrador)
--  daniel   → empleado2026#!     (Empleado)
--  carlos   → Cliente#2026!      (Cliente - no puede acceder al panel)
-- ================================================================

INSERT INTO Usuarios
    (nombre, apellidos, email, telefono, dni, username, password_hash, rol, activo)
VALUES
('Samuel',  'García López',   'samuel@ignis.com',            '957000001', '11111111A',
 'samuel',   'PLAINTEXT:admin#2026!',       'Administrador', TRUE),
('Daniel',  'Martínez Ruiz',  'daniel@ignis.com',            '600222333', '22222222B',
 'daniel',   'PLAINTEXT:empleado2026#!',    'Empleado',      TRUE),
('Carlos',  'Fernández Díaz', 'carlos@cliente.com',          '666444555', '33333333C',
 'carlos',   'PLAINTEXT:Cliente#2026!',     'Cliente',       TRUE);

-- Clientes de demostración (10 clientes con nombres aleatorios)
INSERT INTO Usuarios
    (nombre, apellidos, email, telefono, dni, username, password_hash, rol, activo)
VALUES
('Alejandro', 'Vega Serrano',      'alejandro.vega@email.com',    '611100001', '41111111A', 'alejandro.vega',   'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Marta',     'Iglesias Fuentes',  'marta.iglesias@email.com',    '622200002', '42222222B', 'marta.iglesias',   'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Pablo',     'Ríos Castellano',   'pablo.rios@email.com',        '633300003', '43333333C', 'pablo.rios',       'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Lucía',     'Navarro Prieto',    'lucia.navarro@email.com',     '644400004', '44444444D', 'lucia.navarro',    'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Javier',    'Herrero Blanco',    'javier.herrero@email.com',    '655500005', '45555555E', 'javier.herrero',   'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Sofía',     'Molina Campos',     'sofia.molina@email.com',      '666600006', '46666666F', 'sofia.molina',     'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Andrés',    'Jiménez Lara',      'andres.jimenez@email.com',    '677700007', '47777777G', 'andres.jimenez',   'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Elena',     'Romero Pascual',    'elena.romero@email.com',      '688800008', '48888888H', 'elena.romero',     'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Marcos',    'Santos Delgado',    'marcos.santos@email.com',     '699900009', '49999999I', 'marcos.santos',    'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE),
('Carmen',    'Flores Aguirre',    'carmen.flores@email.com',     '611122233', '50000000J', 'carmen.flores',    'PLAINTEXT:Cliente#2026!', 'Cliente', TRUE);

-- Vehículos de demostración
INSERT INTO Vehiculos
    (matricula, marca, modelo, anio, color, kilometros, num_puertas,
     tipo_combustible, traccion, potencia_cv, aceleracion_0_100, precio,
     estado, disponibilidad, destacado, descripcion, imagen_url)
VALUES
('1234ABC', 'Ferrari',      '488 GTB',      2022, 'Rojo Rosso',       5000,  2,
 'Gasolina', 'Trasera', 670, 3.0, 285000.00, 'Seminuevo', 'Disponible', TRUE,
 'Motor V8 turbo biturbo de 670 CV. Certificado Ferrari Approved.', 'ferrari-488.jpg'),

('5678DEF', 'Lamborghini',  'Huracán EVO',  2023, 'Amarillo',         1200,  2,
 'Gasolina', '4x4',    640, 2.9, 320000.00, 'Nuevo',     'Disponible', TRUE,
 'Motor V10 atmosférico de 640 CV con tracción integral.', 'lamborghini-huracan.jpg'),

('9012GHI', 'Porsche',      '911 Carrera S',2021, 'Negro',           15000,  2,
 'Gasolina', 'Trasera', 450, 3.7, 145000.00, 'Ocasión',   'Disponible', FALSE,
 'Bóxer 3.0 biturbo, PDK 8 velocidades. Historial oficial.', 'porsche-911.jpg'),

('3456JKL', 'McLaren',      '720S',         2022, 'Plata',            8000,  2,
 'Gasolina', 'Trasera', 720, 2.8, 250000.00, 'Seminuevo', 'Disponible', TRUE,
 'Chasis monocasco de fibra de carbono. V8 4.0 biturbo.', 'mclaren-720s.jpg'),

('7890MNO', 'Aston Martin', 'Vantage',      2023, 'Verde Británico',   500,  2,
 'Gasolina', 'Trasera', 510, 3.6, 185000.00, 'Nuevo',     'Disponible', FALSE,
 'AMG V8 4.0 biturbo. Elegancia y deportividad al límite.', 'aston-vantage.jpg'),

('2345PQR', 'BMW',          'M8 Competition',2022,'Azul Frozen',     12000,  2,
 'Gasolina', '4x4',    625, 3.2, 165000.00, 'Seminuevo', 'Disponible', FALSE,
 'V8 biturbo 625 CV con xDrive. Gran turismo deportivo extremo.', 'bmw-m8.jpg');

-- Consultas de demostración
INSERT INTO Consultas (id_vehiculo, nombre, email, telefono, mensaje, respondida)
VALUES
(1, 'Carlos Ruiz',   'carlos.ruiz@email.com',   '666123456',
 '¿Puedo concertar visita para el Ferrari 488? Me interesa el historial de mantenimiento.', FALSE),
(2, 'Ana Navarro',   'ana.navarro@email.com',    '677234567',
 '¿Está disponible el Lamborghini para prueba de conducción? ¿Admite financiación?',       FALSE),
(NULL,'Roberto F.',  'roberto@email.com',        '688345678',
 '¿Prevéis tener algún Ferrari SF90 o Porsche GT3 próximamente?',                          TRUE);

-- ================================================================
SELECT CONCAT('✓ BD creada: ', COUNT(*), ' usuarios') AS estado FROM Usuarios
UNION ALL SELECT CONCAT('✓ Vehículos: ', COUNT(*)) FROM Vehiculos
UNION ALL SELECT CONCAT('✓ Consultas: ', COUNT(*)) FROM Consultas;

-- ============================================================
-- Script SQL para el proyecto CRUD-application-fixed
-- Base de datos: perfiles
-- Motor: MySQL 8.x
-- ============================================================

-- Crear la base de datos (si no existe)
DROP DATABASE IF EXISTS perfiles;
CREATE DATABASE perfiles
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE perfiles;

-- ============================================================
-- Tabla: perfil
-- Tabla padre que almacena los datos comunes de autenticación
-- y datos personales de todos los perfiles (usuarios y admins).
-- ============================================================
CREATE TABLE perfil (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    email       VARCHAR(255) NOT NULL UNIQUE,
    contrasena  VARCHAR(255) NOT NULL,
    nombre      VARCHAR(100) NOT NULL,
    apellido    VARCHAR(100) NOT NULL,
    telefono    VARCHAR(20)  NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Tabla: usuario
-- Tabla hija que extiende perfil con el atributo "genero".
-- La clave primaria es a la vez FK hacia perfil (herencia).
-- ON DELETE CASCADE: al eliminar un perfil, se elimina el usuario.
-- ============================================================
CREATE TABLE usuario (
    id     INT PRIMARY KEY,
    genero VARCHAR(50) NOT NULL,
    CONSTRAINT fk_usuario_perfil
        FOREIGN KEY (id) REFERENCES perfil(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Tabla: admin
-- Tabla hija que extiende perfil con "cuenta_corriente".
-- Misma estrategia de herencia que usuario.
-- ============================================================
CREATE TABLE admin (
    id               INT PRIMARY KEY,
    cuenta_corriente DOUBLE NOT NULL DEFAULT 0.0,
    CONSTRAINT fk_admin_perfil
        FOREIGN KEY (id) REFERENCES perfil(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ============================================================
-- Datos de prueba
-- ============================================================

-- Insertar perfiles base
INSERT INTO perfil (email, contrasena, nombre, apellido, telefono) VALUES
    ('admin@admin.com',    'admin123',    'Admin',    'Principal',  '600000000'),
    ('juan@correo.com',    'juan1234',    'Juan',     'García',     '611111111'),
    ('maria@correo.com',   'maria1234',   'María',    'López',      '622222222'),
    ('carlos@correo.com',  'carlos1234',  'Carlos',   'Martínez',   '633333333'),
    ('ana@correo.com',     'ana1234',     'Ana',      'Rodríguez',  '644444444');

-- Insertar admin (id = 1, corresponde a admin@admin.com)
INSERT INTO admin (id, cuenta_corriente) VALUES
    (1, 10000.00);

-- Insertar usuarios (ids 2-5)
INSERT INTO usuario (id, genero) VALUES
    (2, 'Masculino'),
    (3, 'Femenino'),
    (4, 'Masculino'),
    (5, 'Femenino');

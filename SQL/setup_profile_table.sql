-- ============================================================
-- Script SQL para actualizar la tabla 'profile'
-- Base de datos: api (localhost:3306)
-- ============================================================
-- IMPORTANTE: Ejecutar este script ANTES de implementar el código Java
-- ============================================================

USE api;

-- Agregar columna id como PRIMARY KEY si no existe
ALTER TABLE profile
ADD COLUMN id INT AUTO_INCREMENT PRIMARY KEY FIRST;

-- Agregar todas las columnas necesarias para los perfiles
ALTER TABLE profile
ADD COLUMN apellido_paterno VARCHAR(100),
ADD COLUMN apellido_materno VARCHAR(100),
ADD COLUMN fecha_nacimiento DATE NOT NULL,
ADD COLUMN edad INT NOT NULL,
ADD COLUMN genero VARCHAR(20) NOT NULL,
ADD COLUMN pais VARCHAR(100) NOT NULL,
ADD COLUMN correo_electronico VARCHAR(255) UNIQUE,
ADD COLUMN telefono VARCHAR(20),
ADD COLUMN celular VARCHAR(20),
ADD COLUMN direccion VARCHAR(255),
ADD COLUMN foto_url VARCHAR(500);

-- Crear índice compuesto para optimizar las búsquedas de matchmaking
-- Este índice mejora el rendimiento de las consultas por genero, pais y edad
CREATE INDEX idx_matchmaking ON profile(genero, pais, edad);

-- Mostrar la estructura actualizada de la tabla
DESCRIBE profile;

-- ============================================================
-- Notas:
-- - fecha_nacimiento, edad, genero, pais son NOT NULL (requeridos)
-- - correo_electronico tiene restricción UNIQUE (no duplicados)
-- - apellido_paterno, apellido_materno son opcionales (NULL permitido)
-- - telefono, celular, direccion, foto_url son opcionales
-- ============================================================

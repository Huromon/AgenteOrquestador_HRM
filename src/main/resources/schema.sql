-- 1) Crear la base de datos
CREATE DATABASE IF NOT EXISTS escuela;


USE escuela;

-- 2) Crear tablas (Alumno 1 --- N Nota)

-- Tabla de alumnos (solo nombre como dato de dominio; id es la clave primaria técnica)
CREATE TABLE IF NOT EXISTS alumnos (
    id     BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    CONSTRAINT uk_alumnos_nombre UNIQUE (nombre)
);

-- Tabla de notas (solo valor como dato de dominio; alumno_id es la clave foránea)
CREATE TABLE IF NOT EXISTS notas (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    valor     DOUBLE NOT NULL,
    alumno_id BIGINT NOT NULL,
    CONSTRAINT fk_notas_alumno
        FOREIGN KEY (alumno_id) REFERENCES alumnos (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_notas_valor CHECK (valor >= 0 AND valor <= 10)
);

CREATE DATABASE IF NOT EXISTS cimad;

USE cimad; 

CREATE TABLE usuarios (
	id BIGINT PRIMARY KEY AUTO_INCREMENT, 
    dni INT UNIQUE NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL, 
    direccion VARCHAR(100) NOT NULL, 
    telefono VARCHAR(20) NOT NULL, 
    email VARCHAR(100) NOT NULL,
    rol ENUM('PACIENTE', 'MEDICO', 'ADMIN') NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1, 
    pass_hash CHAR(60) NOT NULL,
    creado TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE pacientes (
	id_usuario BIGINT PRIMARY KEY,
	FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
);

UPDATE usuarios SET pass_hash = '$2a$10$6WnK0Cz5qQnIrUV5AymK3u6zX4COnv3a9j3dYr.5cn6F7uZL4GV0K' WHERE dni = 897878;


CREATE TABLE medicos (
	id_usuario BIGINT PRIMARY KEY,
    matricula VARCHAR(30) UNIQUE NOT NULL,
    descripcion TEXT, 
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
);

CREATE TABLE especialidades (
	id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) UNIQUE NOT NULL, 
    descripcion VARCHAR(255)
); 
    
CREATE TABLE historia_clinica (
	id_historia BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_paciente BIGINT NOT NULL,
    id_medico BIGINT NOT NULL,
    fecha DATE NOT NULL, 
    descripcion TEXT NOT NULL, 
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_usuario),
    FOREIGN KEY (id_medico) REFERENCES medicos(id_usuario)
);

CREATE TABLE medico_especialidad (
	id_medico BIGINT NOT NULL, 
    id_especialidad INT NOT NULL,
    PRIMARY KEY (id_medico, id_especialidad),
    FOREIGN KEY (id_medico) REFERENCES medicos(id_usuario),
	FOREIGN KEY (id_especialidad) REFERENCES especialidades(id)
);

CREATE TABLE agenda (
	id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_medico BIGINT NOT NULL, 
    dia_semana TINYINT NOT NULL CHECK (dia_semana BETWEEN 1 AND 7),
    hora_inicio TIME NOT NULL, 
    hora_fin TIME NOT NULL, 
    intervalo SMALLINT NOT NULL CHECK (intervalo IN (10, 15, 20, 30, 45, 60)),
    FOREIGN KEY (id_medico) REFERENCES medicos(id_usuario)
);

CREATE TABLE turnos (
	id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_medico BIGINT NOT NULL, 
    id_paciente BIGINT NOT NULL, 
    id_especialidad INT NOT NULL, 
    fecha DATETIME NOT NULL,
    estado ENUM('CANCELADO', 'ATENDIDO', 'NO_ASISTIO', 'AGENDADO') NOT NULL DEFAULT 'AGENDADO',
    creado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_usuario),
    FOREIGN KEY (id_medico) REFERENCES medicos(id_usuario),
    FOREIGN KEY (id_especialidad) REFERENCES especialidades(id)
);

CREATE TABLE recetas (
	id BIGINT PRIMARY KEY AUTO_INCREMENT,
    id_medico BIGINT NOT NULL, 
    id_paciente BIGINT NOT NULL,
    mime VARCHAR(100) NOT NULL, 
    archivo LONGBLOB NOT NULL, 
    creado TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_paciente) REFERENCES pacientes(id_usuario),
    FOREIGN KEY (id_medico) REFERENCES medicos(id_usuario)
);

CREATE TABLE  padron_medicos (
  dni INT PRIMARY KEY,
  matricula VARCHAR(30) NOT NULL,
  habilitado TINYINT(1) NOT NULL DEFAULT 1
);


INSERT INTO padron_medicos (dni, matricula) VALUES
(123123, 'MAT-12345'),
(456234, 'MAT-54321');

INSERT INTO usuarios (dni, nombre, apellido, direccion, telefono, email, rol, pass_hash) 
VALUES ('123123', 'Rick', 'Grimes', 'Atlanta 123', '234234234', 'rickgrimes@gmail,com', 'MEDICO', '<hash-bcrypt>'),
       ('456234', 'Lori', 'Grimes', 'Atlanta 123', '123423522', 'lorigrimes@gmail,com', 'MEDICO', '<hash-bcrypt>'),
	   ('32123', 'Daryl', 'Dixon', 'Georgia 321', '34545657', 'daryldixon@gmail,com', 'PACIENTE', '<hash-bcrypt>'),
	   ('321234', 'Glenn', 'Rhee', 'Michigan 31', '928342728', 'glenrhee@gmail,com', 'PACIENTE', '<hash-bcrypt>'),
       ('897878', 'Carol', 'Peletier', 'Atlanta 543', '9384757', 'carolpeletier@gmail,com', 'ADMIN', '<hash-bcrypt>');
       

INSERT INTO medicos (id_usuario, matricula, descripcion)
VALUES (1, 'MAT-12345', 'Especialista en diabetología'),
	   (2, 'MAT-54321', 'Especialista en clínica médica');

INSERT INTO pacientes (id_usuario) VALUES (3), (4);

INSERT INTO especialidades (nombre, descripcion)
VALUES ('Cardiología', 'Diagnóstico y tratamiento de enfermedades del corazón, los vasos sanguíneos y el sistema circulatorio.'),
	   ('Diabetología', 'Estudio, diagnóstico, tratamiento y seguimiento de la Diabetes Mellitus'),
	   ('Clínica médica', 'Atención general de pacientes adultos.');
       
INSERT INTO medico_especialidad (id_medico, id_especialidad)
VALUES (1, 2),
	   (2, 3);

INSERT INTO agenda (id_medico, dia_semana, hora_inicio, hora_fin, intervalo)
VALUES (1, 2, '09:00:00', '13:00:00', 30),
	   (1, 3, '08:00:00', '14:00:00', 30);  
       
INSERT INTO turnos (id_medico, id_paciente, id_especialidad, fecha, estado)
VALUES (1, 3, 1, '2025-10-02 10:00:00', 'ATENDIDO'),
       (1, 4, 1, '2025-10-05 10:30:00', 'AGENDADO'),
	   (2, 3, 3, '2025-10-01 08:00:00', 'CANCELADO'),
       (2, 4, 3, '2025-10-15 11:30:00', 'AGENDADO');

INSERT INTO historia_clinica (id_paciente, id_medico, fecha, descripcion)
VALUES (3, 1, '2025-10-02', 'Consulta inicial, paciente refiere dolor de cabeza.');

INSERT INTO recetas (id_medico, id_paciente, mime, archivo)
VALUES (1, 3, 'archivo/pdf', 0x25504446); 

USE cimad;

INSERT INTO usuarios (dni, nombre, apellido, direccion, telefono, email, rol, pass_hash)
VALUES (99999999,'Admin','CIMAD','Oficina Central','0000000000','admin@cimad.local','ADMIN','$2a$10$Qp7sK7D5Z0zK2ohZfGQpP.Y/fL31K7xqH4P4OQw.Z6mXwq03vXYGC'
);


-- Consultas 
-- Listar pacientes
SELECT u.id, u.nombre, u.apellido, u.email
FROM usuarios u 
JOIN pacientes p ON u.id = p.id_usuario;

-- Listar todos los medicos
SELECT * FROM usuarios;

-- Listar medicos por el mismo apellido
SELECT u.id, u.nombre, u.apellido, m.matricula, m.descripcion
FROM medicos m
JOIN usuarios u ON m.id_usuario = u.id
WHERE u.apellido = 'Grimes';

UPDATE usuarios
SET pass_hash = '$2b$10$ytJC.KlIadoKyzAn/3tIm.yJGbtLbDci9V09RYrLMJcp47oOx.yB.'
WHERE dni = 123123;

-- Lista pacientes y sus turnos
SELECT u.nombre, u.apellido, t.fecha, t.estado, e.nombre AS especialidad
FROM pacientes p
JOIN usuarios u ON p.id_usuario = u.id
JOIN turnos t ON t.id_paciente = p.id_usuario
JOIN especialidades e ON t.id_especialidad = e.id;

-- Agenda de medico por nombre y apellido
SELECT u.nombre, u.apellido, a.dia_semana, a.hora_inicio, a.hora_fin, a.intervalo
FROM agenda a
JOIN medicos m ON a.id_medico = m.id_usuario
JOIN usuarios u ON m.id_usuario = u.id
WHERE u.nombre = 'Rick' AND u.apellido = 'Grimes';

-- Cantidad de turnos atendidos por medicos
SELECT u.nombre, u.apellido, COUNT(*) AS cantidad_turnos
FROM turnos t
JOIN medicos m ON t.id_medico = m.id_usuario
JOIN usuarios u ON m.id_usuario = u.id
WHERE t.estado = 'ATENDIDO'
GROUP BY u.nombre, u.apellido;

-- registro como paciente
SELECT u.*
FROM usuarios u
JOIN pacientes p ON p.id_usuario = u.id
ORDER BY u.id DESC
LIMIT 10;

-- registro como medico
SELECT u.*, m.matricula, m.descripcion
FROM usuarios u
JOIN medicos m ON m.id_usuario = u.id
ORDER BY u.id DESC
LIMIT 10;

SELECT 
    u.nombre AS paciente,
    u.apellido AS paciente_apellido,
    e.nombre AS especialidad,
    CONCAT(med.apellido, ', ', med.nombre) AS medico,
    t.fecha,
    t.hora,
    t.estado
FROM turnos t
JOIN pacientes p ON p.id_usuario = t.id_paciente
JOIN usuarios u ON u.id = p.id_usuario
JOIN especialidades e ON e.id = t.id_especialidad
JOIN medicos m ON m.id_usuario = t.id_medico
JOIN usuarios med ON med.id = m.id_usuario
WHERE u.nombre = 'Nara'
  AND u.apellido = 'Princic';
  
-- modificaciones
ALTER TABLE turnos
  DROP COLUMN id_especialidad,
  MODIFY fecha DATE NOT NULL,
  ADD COLUMN hora TIME NOT NULL AFTER fecha;

ALTER TABLE turnos
  MODIFY fecha DATETIME NOT NULL;

CREATE UNIQUE INDEX uq_turno_unico ON turnos (id_medico, fecha);

CREATE INDEX idx_turnos_paciente_fecha ON turnos (id_paciente, fecha);

ALTER TABLE turnos
  ADD COLUMN hora TIME AFTER fecha;

UPDATE turnos SET hora = TIME(fecha);
UPDATE turnos SET hora = '00:00:00' WHERE hora IS NULL;

ALTER TABLE turnos
  MODIFY hora TIME NOT NULL;
  
  


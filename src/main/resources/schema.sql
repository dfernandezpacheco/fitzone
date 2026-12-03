CREATE SCHEMA IF NOT EXISTS fitzone;

CREATE TABLE IF NOT EXISTS fitzone.usuario (
    id SERIAL PRIMARY KEY,
    usuario VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    rol INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS fitzone.plan (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    precio_mesual DOUBLE PRECISION NOT NULL,
    tipo SMALLINT NOT NULL
);

CREATE TABLE IF NOT EXISTS fitzone.socio (
    id SERIAL PRIMARY KEY,
    dni VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    telefono VARCHAR(30),
    fecha_alta DATE NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    matricula VARCHAR(15),
    id_usuario INTEGER REFERENCES fitzone.usuario(id),
    id_plan INTEGER REFERENCES fitzone.plan(id)
);

CREATE TABLE IF NOT EXISTS fitzone.monitor (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    telefono INTEGER
);

CREATE TABLE IF NOT EXISTS fitzone.actividad (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    hora TIME NOT NULL,
    duracion TIME NOT NULL,
    sala VARCHAR(80) NOT NULL,
    aforo_maximo INTEGER NOT NULL,
    dia TIMESTAMP NOT NULL,
    id_monitor INTEGER REFERENCES fitzone.monitor(id)
);

CREATE TABLE IF NOT EXISTS fitzone.reserva (
    id SERIAL PRIMARY KEY,
    fecha_reserva TIMESTAMP NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    id_socio INTEGER REFERENCES fitzone.socio(id),
    id_actividad INTEGER REFERENCES fitzone.actividad(id),
    asistio BOOLEAN
);

CREATE TABLE IF NOT EXISTS fitzone.cuota (
    id SERIAL PRIMARY KEY,
    mes INTEGER NOT NULL,
    anio INTEGER NOT NULL,
    importe NUMERIC(10, 2) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    fecha_pago TIMESTAMP,
    id_socio INTEGER REFERENCES fitzone.socio(id)
);

CREATE TABLE IF NOT EXISTS fitzone.acceso (
    id SERIAL PRIMARY KEY,
    fecha_hora_entrada TIMESTAMP NOT NULL,
    hora_salida TIMESTAMP,
    tipo_resultado VARCHAR(20) NOT NULL,
    motivo_denegacion INTEGER,
    "ticket parking" BOOLEAN,
    id_socio INTEGER REFERENCES fitzone.socio(id)
);
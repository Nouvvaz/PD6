CREATE TABLE IF NOT EXISTS stand (
    id INT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    area DECIMAL(8,2) NOT NULL,
    estado VARCHAR(15) NOT NULL
);

CREATE TABLE IF NOT EXISTS editorial (
    id INT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    correo VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservacion (
    id INT PRIMARY KEY,
    id_editorial INT NOT NULL,
    id_stand INT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    costo_total DECIMAL(10,2) NOT NULL,
    fecha_limite DATE NOT NULL,
    FOREIGN KEY (id_editorial) REFERENCES editorial(id),
    FOREIGN KEY (id_stand) REFERENCES stand(id)
);

CREATE TABLE IF NOT EXISTS pago (
    id INT PRIMARY KEY,
    id_reservacion INT NOT NULL,
    monto DECIMAL(10,2) NOT NULL,
    fecha DATE NOT NULL,
    FOREIGN KEY (id_reservacion) REFERENCES reservacion(id)
);

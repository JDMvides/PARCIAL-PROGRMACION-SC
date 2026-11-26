CREATE TABLE IF NOT EXISTS habitaciones (
    numero TEXT PRIMARY KEY,
    piso INTEGER NOT NULL,
    tipo TEXT NOT NULL,
    capacidad INTEGER NOT NULL
);

CREATE TABLE IF NOT EXISTS reservas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    huesped TEXT NOT NULL,
    habitacion_numero TEXT NOT NULL,
    fecha_entrada TEXT NOT NULL,
    fecha_salida TEXT NOT NULL,
    personas INTEGER NOT NULL,
    desayuno INTEGER NOT NULL DEFAULT 0,
    parqueadero INTEGER NOT NULL DEFAULT 0,
    salida_tardia INTEGER NOT NULL DEFAULT 0,
    minibar NUMERIC NOT NULL DEFAULT 0 CHECK (minibar >= 0),
    FOREIGN KEY (habitacion_numero) REFERENCES habitaciones(numero)
);

INSERT OR IGNORE INTO habitaciones (numero, piso, tipo, capacidad) VALUES
    ('204', 2, 'Sencilla', 1),
    ('310', 3, 'Doble', 3),
    ('501', 5, 'Suite', 4),
    ('502', 5, 'Suite', 4);

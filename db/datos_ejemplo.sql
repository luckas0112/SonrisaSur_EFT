
USE sonrisasur;

INSERT INTO paciente (rut, nombre_completo, telefono) VALUES
    ('12345678-5', 'Camila Rojas Soto',   '912345678'),
    ('15234567-4', 'Diego Fuentes Mora',  '987654321'),
    ('9876543-3',  'Valentina Pino Díaz', '955512345');

INSERT INTO tratamiento (codigo, descripcion, pieza_dental, duracion_min, id_paciente, id_tipo, id_estado) VALUES
    ('TR-0001', 'Corrección de apiñamiento dental', 11, 60, 1, 1, 2),
    ('TR-0002', 'Tratamiento de conducto molar',    19, 90, 2, 2, 1),
    ('TR-0003', 'Alineación con férulas',           21, 45, 3, 1, 1);

INSERT INTO ortodoncia (codigo, tipo_aparato, meses) VALUES
    ('TR-0001', 'METALICO',  12),
    ('TR-0003', 'ALINEADOR', 18);

INSERT INTO endodoncia (codigo, conductos, complejidad) VALUES
    ('TR-0002', 3, 'ALTA');

# Clínica Dental SonrisaSur

Aplicación de escritorio (JavaFX + MySQL) para gestionar los tratamientos dentales
de una consulta: registrar, consultar, editar y eliminar tratamientos, controlar su
estado y calcular el costo estimado de cada uno.

## Cómo ejecutarla

1. Ejecuta `db/sonrisasur.sql` en MySQL (crea la base `sonrisasur`, las tablas y los datos iniciales).
   Opcional: `db/datos_ejemplo.sql` agrega 3 pacientes y 3 tratamientos de ejemplo.
2. En `src/main/java/cl/duoc/sonrisasur/dao/ConexionBD.java` cambia `TU_CLAVE_AQUI` por tu contraseña de MySQL.
3. Abre el proyecto en IntelliJ IDEA, recarga Maven y ejecuta la clase `Launcher`.

## Arquitectura (MVC + Repository + DAO)

```
FXML (vistas) → Controller → Repository → DAO (interfaz) → MySQL
```

| Paquete | Contenido |
|---|---|
| `model` | `Tratamiento` (abstracta), `Ortodoncia`, `Endodoncia`, `Paciente`, interfaz `Confirmable`, enums de listas cerradas |
| `dao` | Interfaces `TratamientoDAO` y `PacienteDAO`, implementaciones MySQL y `ConexionBD` |
| `repository` | `TratamientoRepository`: reglas de negocio y operaciones sobre la colección |
| `controller` | `MainController` (vista principal) y `FormularioController` (vista secundaria) |
| `exception` | `ValidacionException`, `ReglaNegocioException`, `PersistenciaException` |
| `resources` | Vistas `.fxml` y hoja de estilos `estilos.css` |

`App` es el único lugar que elige las implementaciones concretas de los DAO; los
controladores solo conocen el Repository.

## Reglas del caso

- Código `TR-` + 4 dígitos, único e inmodificable.
- Estados: Agendado → En curso → Finalizado (siempre se registra como Agendado).
- Máximo 3 tratamientos por paciente.
- Máximo 10 ortodoncias y 8 endodoncias sin finalizar.
- Costo: Ortodoncia $120.000 + $20.000 por mes (+$80.000 si es alineador);
  Endodoncia $55.000 + $15.000 por conducto (+$20.000 si la complejidad es alta).

## Documentación

- `db/sonrisasur.sql`: script de la base de datos.
- `docs/MER_SonrisaSur.png`: modelo entidad-relación normalizado (3FN). Fuente editable en `docs/mer.dot`.

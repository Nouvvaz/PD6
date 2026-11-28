# Sistema de stands para editoriales

Sistema en Java para administrar stands, editoriales, reservaciones y los pagos (abonos) de cada reservacion. Usa el patron MVC con una capa de persistencia JDBC y un paquete propio de excepciones. La base de datos es H2 en modo archivo (se crea sola en `data/`).

## Requisitos

- JDK 25 o superior
- Maven 3.8+

## Ejecucion

```bash
mvn compile exec:java
```

Demostracion automatica (reinicia la BD, carga datos, muestra los listados de pagos y provoca cada excepcion):

```bash
mvn compile exec:java -Dexec.args="--demo"
```

El `main()` confirma la conexion a la BD, crea las tablas si no existen y abre un menu con las operaciones de Stands, Editoriales, Reservaciones y Pagos.

## Estructura

```
src/main/java/com/stands
├── Main.java
├── Demo.java
├── modelo           Stand, Editorial, Reservacion, Pago, EstadoStand
├── vista            ConsolaVista
├── controlador      StandController, EditorialController, ReservacionController, PagoController
├── persistencia     ConexionBD, CrudDAO, StandDAO, EditorialDAO, ReservacionDAO, PagoDAO, SqlErrores
└── excepciones      StandsException y sus subclases
src/main/resources/schema.sql
docs/schema.sql
```

## Modelo de datos

```mermaid
erDiagram
    EDITORIAL ||--o{ RESERVACION : realiza
    STAND ||--o{ RESERVACION : "es reservado en"
    RESERVACION ||--o{ PAGO : recibe

    STAND {
        int id PK
        varchar nombre
        decimal area
        varchar estado
    }
    EDITORIAL {
        int id PK
        varchar nombre
        varchar correo
    }
    RESERVACION {
        int id PK
        int id_editorial FK
        int id_stand FK
        date fecha_inicio
        date fecha_fin
        decimal costo_total
        date fecha_limite
    }
    PAGO {
        int id PK
        int id_reservacion FK
        decimal monto
        date fecha
    }
```

### Cambios respecto a la entrega anterior

- Nueva entidad **PAGO**, relacionada 1:N con RESERVACION (una reservacion puede tener varios abonos; cada abono pertenece a una sola reservacion).
- **RESERVACION** recibe dos columnas nuevas: `costo_total` y `fecha_limite`. El costo vive en la reservacion y no en la editorial porque cada editorial puede reservar mas de una vez y el costo depende del stand y las fechas.
- STAND y EDITORIAL no cambian. Las relaciones existentes (EDITORIAL 1:N RESERVACION y STAND 1:N RESERVACION) se mantienen.

## Arquitectura

```mermaid
classDiagram
    direction LR

    class ConsolaVista
    class StandController
    class EditorialController
    class ReservacionController
    class PagoController

    class CrudDAO~T~ {
        <<interface>>
        +insertar(T)
        +actualizar(T)
        +eliminar(int)
        +buscar(int) Optional~T~
        +listar() List~T~
    }
    class StandDAO
    class EditorialDAO
    class ReservacionDAO {
        +existeCruce(idStand, inicio, fin, excluirId) boolean
    }
    class PagoDAO {
        +listarPorMes(YearMonth) List~Pago~
        +listarPorReservacion(int) List~Pago~
        +totalPagado(int) BigDecimal
    }
    class ConexionBD {
        +obtener() Connection
        +inicializar()
        +descripcion() String
    }
    class SqlErrores {
        +traducir(SQLException, entidad, id) StandsException
    }

    ConsolaVista --> StandController
    ConsolaVista --> EditorialController
    ConsolaVista --> ReservacionController
    ConsolaVista --> PagoController

    StandController --> StandDAO
    EditorialController --> EditorialDAO
    ReservacionController --> ReservacionDAO
    ReservacionController --> StandDAO
    ReservacionController --> EditorialDAO
    ReservacionController --> PagoDAO
    PagoController --> PagoDAO
    PagoController --> ReservacionDAO

    CrudDAO <|.. StandDAO
    CrudDAO <|.. EditorialDAO
    CrudDAO <|.. ReservacionDAO
    CrudDAO <|.. PagoDAO

    StandDAO ..> ConexionBD
    EditorialDAO ..> ConexionBD
    ReservacionDAO ..> ConexionBD
    PagoDAO ..> ConexionBD
    StandDAO ..> SqlErrores
    EditorialDAO ..> SqlErrores
    ReservacionDAO ..> SqlErrores
    PagoDAO ..> SqlErrores
```

Capas:

- **Vista**: lee datos de consola, llama al controlador y muestra resultados o el mensaje de la excepcion. No conoce JDBC.
- **Controlador**: valida los datos y aplica las reglas de negocio (cruces de reservaciones, reglas de pagos). No conoce SQL.
- **Persistencia**: unica capa con `java.sql`. `ConexionBD` solo abre conexiones; los DAO solo ejecutan sentencias.
- **Modelo**: registros inmutables sin logica de acceso a datos.

## Estrategia de CRUD

Se uso **un DAO y un controlador por entidad**, todos con la misma interfaz `CrudDAO<T>`. Las operaciones de las cuatro entidades se parecen, pero cada una tiene consultas y reglas propias (cruces en reservaciones, totales y fechas en pagos), y juntarlas en una sola clase la volveria dificil de mantener. La conexion queda separada en `ConexionBD`, asi que los DAO no saben cual es la URL ni el usuario.

Para **PAGOS**:

| Operacion | Metodo | Donde |
|---|---|---|
| Registrar pago (alta) | `PagoController.registrar` / `PagoDAO.insertar` | Controlador valida, DAO inserta |
| Modificar pago | `PagoController.modificar` / `PagoDAO.actualizar` | Revalida contra el saldo sin contar el pago anterior |
| Eliminar pago | `PagoController.eliminar` / `PagoDAO.eliminar` | |
| Buscar pago | `PagoController.buscar` / `PagoDAO.buscar` | |
| Listar todos | `PagoController.listar` / `PagoDAO.listar` | |
| Pagos de un mes | `PagoController.listarPorMes(anio, mes)` / `PagoDAO.listarPorMes(YearMonth)` | Consulta por rango `[primer dia, primer dia del mes siguiente)` |
| Pagos de una reservacion | `PagoController.listarPorReservacion(id)` / `PagoDAO.listarPorReservacion` | Verifica antes que la reservacion exista |
| Estado de cuenta | `PagoController.estadoCuenta(id)` | Total, pagado y saldo |

Reglas al registrar un pago:

1. El monto debe ser mayor a cero.
2. La reservacion debe existir.
3. La fecha del pago no puede ser posterior a la `fecha_limite` de la reservacion.
4. La suma de abonos no puede superar el `costo_total`; cuando el saldo llega a cero la reservacion queda liquidada.

Otras reglas de reservacion: no se permiten dos reservaciones del mismo stand con fechas que se traslapen, la `fecha_limite` no puede ser posterior al inicio y el costo total no se puede bajar por debajo de lo ya pagado. No se puede borrar una reservacion, editorial o stand que tenga registros relacionados.

## Excepciones

Paquete `com.stands.excepciones`. Todas heredan de `StandsException` (verificada), de modo que la vista captura un solo tipo.

| Excepcion | Argumentos | La lanza | Cuando |
|---|---|---|---|
| `StandsException` | `mensaje`, `causa` (opcional) | Clase base | |
| `IdDuplicadoException` | `entidad`, `id` | DAO (via `SqlErrores`, SQLState 23505) | Insertar con un id existente |
| `EntidadNoEncontradaException` | `entidad`, `id` | DAO (actualizar/eliminar sin filas afectadas) y controladores (buscar, referencias) | El registro no existe |
| `EntidadConDependenciasException` | `entidad`, `id` | DAO (via `SqlErrores`, SQLState 23503) | Eliminar algo con registros relacionados |
| `ReservacionCruzadaException` | `idStand`, `inicio`, `fin` | `ReservacionController` | El stand ya esta reservado en ese rango |
| `PagoInvalidoException` | `motivo` | `PagoController` | Monto <= 0, pago fuera de fecha limite o mayor al saldo |
| `DatosInvalidosException` | `motivo` | Controladores | Campos vacios, ids no positivos, fechas incoherentes |
| `PersistenciaException` | `mensaje`, `causa` | `ConexionBD`, DAO (via `SqlErrores`) | Cualquier otro fallo de JDBC |

Las excepciones de datos se lanzan en la capa de persistencia (porque solo ahi se sabe lo que respondio la BD) y las de reglas de negocio en el controlador. La vista solo las captura y muestra el mensaje.

## Entrega

- Video de explicacion (maximo 5 min): https://drive.google.com/file/d/1K-3fZuUF8bvKWAFJDOlYB0AJZW7TaCBP/view?usp=sharing

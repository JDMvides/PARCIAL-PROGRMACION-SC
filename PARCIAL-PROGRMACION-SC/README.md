# HotelLibre - Variante 4

Aplicación de escritorio para administrar reservas de hotel. Proyecto del parcial del tercer corte de Programación 1.

## Datos del estudiante

- **Nombre completo:** Joseph David Gomez Argote
- **Programa:** Ing Sistemas
- **Grupo:** SC
- **Docente:** Andrés Castaño

## Tecnologías

- Java 17 o superior
- Swing para la interfaz gráfica
- SQLite para la persistencia
- JDBC y Maven

La aplicación crea `hotel.db` al iniciar y ejecuta el script `src/main/resources/database.sql`. La base contiene las tablas de habitaciones y reservas; las habitaciones de los casos de prueba se cargan inicialmente.

## Requisitos

1. Instalar un JDK 17 o superior.
2. Instalar Apache Maven 3.9 o superior.
3. Tener conexión a internet la primera vez que se ejecute Maven, para descargar la dependencia JDBC de SQLite.

## Ejecutar la aplicación

Desde la raíz del proyecto:

```powershell
mvn clean compile exec:java
```

En Windows, si se está usando la copia local de Maven del entorno de desarrollo:

```powershell
.\.tools\apache-maven-3.9.11\bin\mvn.cmd clean compile exec:java
```

La aplicación abre la ventana Swing. Las fechas se ingresan en formato `AAAA-MM-DD`; el mes de las consultas se ingresa como `AAAA-MM`.

## Ejecutar la prueba de consola

La prueba verifica el guardado, lectura, cálculos, consultas, actualización y eliminación usando una base SQLite temporal que se borra al terminar:

```powershell
mvn exec:java "-Dexec.mainClass=com.hotellibre.PruebaConsola"
```

También se puede usar el Maven local en Windows:

```powershell
.\.tools\apache-maven-3.9.11\bin\mvn.cmd exec:java "-Dexec.mainClass=com.hotellibre.PruebaConsola"
```

## Funcionalidades

- Registrar, consultar, editar y eliminar reservas.
- Calcular alojamiento, servicios opcionales, minibar con IVA y total.
- Consultar las habitaciones ocupadas en una fecha.
- Consultar los ingresos de alojamiento por tipo de habitación en un mes.
- Validar capacidad, fechas y disponibilidad de la habitación.

## Estructura principal

```text
src/main/java/com/hotellibre/
├── excepciones/   Excepciones propias de validación
├── modelo/        Habitaciones, reservas y ReservaBuilder
├── persistencia/  Conexión SQLite e implementación DAO
├── servicio/      Coordinación entre el modelo y el DAO
└── vista/         Interfaz Swing y modelo de la tabla

src/main/resources/database.sql
```

La base de datos local `hotel.db` no se incluye en Git; se crea automáticamente al ejecutar la aplicación.

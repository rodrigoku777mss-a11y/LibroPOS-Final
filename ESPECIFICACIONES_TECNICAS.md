# Especificaciones Técnicas — LibroPOS

## 1. Requisitos del entorno y dependencias
- **Java Development Kit (JDK):** versión **17** configurada en las variables de entorno (`JAVA_HOME` y `PATH`).
- **Apache Maven:** para compilación, gestión de dependencias y ejecución de pruebas automatizadas (`mvn clean compile`, `mvn test`)[cite: 36, 48].
- **Servidor de base de datos:** **MySQL 8** o **MariaDB** (por ejemplo, mediante **XAMPP**) en ejecución antes de iniciar la aplicación[cite: 3, 36].
- **Editor / IDE recomendado:** Visual Studio Code (con extensiones de Java y Maven) o cualquier IDE compatible con proyectos Maven.
- **Dependencias configuradas en `pom.xml`:**
  - `com.mysql:mysql-connector-j` (versión `8.3.0`) para conectividad JDBC.
  - `org.junit.jupiter:junit-jupiter` (versión `5.11.0`) y `maven-surefire-plugin` (`3.2.5`) para pruebas unitarias.

---

## 2. Base de datos y configuración de conexión
1. Inicia el servicio de base de datos en tu entorno local (por ejemplo, el módulo **MySQL** en XAMPP)[cite: 3].
2. Crea la base de datos **`libropos`** e importa el script SQL correspondiente del repositorio para generar las tablas y registros iniciales
3. Revisa los parámetros de conexión en **`src/main/java/com/libropos/dao/ConexionBD.java`** (URL JDBC apuntando a `libropos`, usuario y contraseña de tu servidor local) y ajústalos si tu instalación usa un puerto diferente o contraseña en `root`.

---

## 3. Acceso al sistema (usuarios y contraseñas de ejemplo)
Para iniciar sesión en la ventana de acceso (`LoginVista`), el sistema contempla distintos roles (`ADMINISTRADOR` y `CAJERO`) con vistas y permisos acordes a cada perfil:

- **Rol Administrador (`ADMINISTRADOR`):** 
  - **Usuario:** `admin`
  - **Contraseña:** `1234` 
- **Rol Cajero (`CAJERO`):** 
  - **Usuario:** `cajero1`
  - **Contraseña:** `1234` 


---

## 4. Compilación, pruebas unitarias y ejecución
Abre una terminal en la raíz del repositorio `LibroPOS` y ejecuta:

1. **Compilar el proyecto:**
   ```bash
   mvn clean compile
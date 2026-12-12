# Gestión de Ventas

## Integrantes

- Enzo Palominos
- Britany Carreño

## 1. Descripción del proyecto

Gestión de Ventas es una aplicación móvil Android desarrollada en Kotlin con Jetpack Compose, acompañada de una API REST propia desarrollada con Kotlin y Spring Boot.

Su objetivo es facilitar el registro, consulta y validación de ventas, diferenciando las funcionalidades según el rol del usuario.

### Funcionalidades

- Inicio de sesión con perfiles de vendedor y encargado.
- Registro y consulta de ventas.
- Búsqueda por cliente, código de autorización y estado.
- Aprobación y rechazo de ventas.
- Eliminación de ventas según las reglas del negocio.
- Lectura de códigos QR mediante la cámara.
- Persistencia local mediante Room y SQLite.
- Persistencia remota mediante H2.
- Comunicación con el backend mediante Retrofit.
- Sincronización de ventas desde H2, evitando registros duplicados.
- Consulta del valor de la UF mediante una API externa pública.

La autenticación se realiza localmente mediante credenciales definidas en la aplicación.

## 2. Tecnologías utilizadas

### Aplicación móvil

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Navigation Compose
- Arquitectura MVVM
- Room y SQLite
- Retrofit y Gson
- CameraX y ML Kit
- JUnit
- MockK
- MockWebServer

### Backend

- Kotlin
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- Hibernate
- H2
- Gradle
- Java 21

## 3. Endpoints utilizados

### API propia

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/ventas | Obtiene todas las ventas. |
| GET | /api/ventas/{id} | Obtiene una venta por ID. |
| POST | /api/ventas | Registra una venta. |
| PUT | /api/ventas/{id} | Actualiza una venta existente. |
| DELETE | /api/ventas/{id} | Elimina una venta. |

La aplicación móvil utiliza GET, POST, PUT y DELETE mediante Retrofit. La actualización y eliminación identifican el registro remoto mediante su código de autorización para obtener el ID correspondiente en H2.

El GET individual por ID está disponible en el backend.

### API externa pública

- Proveedor: mindicador.cl
- Endpoint: https://mindicador.cl/api/uf
- Método: GET

Permite obtener el valor de la Unidad de Fomento (UF) y mostrarlo dinámicamente en el menú principal.

## 4. Arquitectura

La aplicación utiliza MVVM, separando la interfaz gráfica, la gestión de estado, la lógica y el acceso a datos.

- View: pantallas desarrolladas con Jetpack Compose.
- ViewModel: validaciones y gestión de estado.
- Repository: acceso a datos locales y remotos.
- DAO: operaciones sobre SQLite mediante Room.
- RetrofitService: comunicación con las APIs REST.

El backend utiliza controladores, entidades y repositorios JPA para gestionar la persistencia en H2.

## 5. Configuración y ejecución

### Ejecutar la API

1. Abrir el proyecto de la API en Visual Studio Code.
2. Abrir una terminal en la carpeta que contiene build.gradle.kts.
3. Ejecutar en Windows:

```powershell
.\gradlew.bat bootRun
```

4. Comprobar que Spring Boot se encuentre ejecutándose en el puerto 8080.

Dirección de la API:

http://localhost:8080/api/ventas

### Base de datos H2

Consola:

http://localhost:8080/h2-console

- JDBC URL: jdbc:h2:mem:gestionventasdb
- Usuario: sa
- Contraseña: vacía

Consulta de ventas:

```sql
SELECT * FROM VENTAS;
```

H2 está configurada en memoria, por lo que sus datos se pierden al detener el servidor.

### Ejecutar la aplicación móvil

1. Abrir Gestión de Ventas en Android Studio.
2. Sincronizar Gradle.
3. Iniciar el emulador.
4. Configurar la conexión con el backend mediante ADB:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

5. Seleccionar la configuración app y presionar Run.

La aplicación utiliza http://localhost:8080/ para comunicarse con el backend mediante el redireccionamiento ADB.

La API externa requiere conexión a Internet.

## 6. Pruebas

| Archivo | Propósito | Resultado |
|---|---|---|
| VentaRepositoryTest.kt | Comprobar el consumo de la API mediante MockWebServer. | 1 prueba aprobada |
| VentaViewModelTest.kt | Comprobar la lógica del ViewModel. | 2 pruebas aprobadas |
| LoginScreenTest.kt | Comprobar elementos e interacción del inicio de sesión. | 2 pruebas aprobadas |

Se ejecutaron cinco pruebas exitosamente. La cobertura total del código no ha sido medida.

## 7. APK firmado

Se generó un APK firmado correspondiente a la variante release mediante Android Studio.

- Archivo: GestionVentas-release.apk
- Almacén de claves: gestionventas.jks
- Alias: gestionventas
- Validez: 25 años

El archivo de firma y sus contraseñas se mantienen de forma privada por seguridad.

## 8. Repositorio y control de versiones

GitHub:

https://github.com/bri0111/GestionVentas

El repositorio permite gestionar las modificaciones y mantener un historial de las contribuciones del equipo.
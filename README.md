Gestión de Ventas
Integrantes
- Enzo Palominos
- Britany Carreño
1. Descripción del proyecto
Gestión de Ventas es una aplicación móvil Android desarrollada en Kotlin con Jetpack Compose, acompañada de una API REST propia desarrollada con Kotlin y Spring Boot. Su objetivo es permitir el registro y la consulta de ventas, con acceso diferenciado por rol de usuario.

La aplicación incluye, según el código fuente revisado:
- Inicio de sesión con perfiles de vendedor y encargado.
- Registro y edición de ventas con tipo de servicio/convenio, fecha, cliente, monto y código de autorización.
- Listado y consulta de ventas.
- Validación del código de autorización y cambio del estado de una venta.
- Eliminación de ventas.
- Lectura de códigos QR mediante la cámara.
- Persistencia local de ventas mediante Room.
- Comunicación con la API propia para enviar ventas y consultar ventas remotas.
Nota: la autenticación que aparece en el código está implementada localmente con credenciales definidas en Credential.kt; no corresponde a un servicio externo de autenticación.

2. Tecnologías utilizadas
Aplicación móvil
- Kotlin
- Android Studio
- Jetpack Compose y Material 3
- Navigation Compose
- Room
- Retrofit y Gson
- CameraX y ML Kit / ZXing para lectura de códigos QR
API propia
- Kotlin
- Spring Boot
- Spring Web MVC
- Spring Data JPA
- H2 en memoria
- Gradle
- Java 21 (toolchain configurada en el proyecto)
3. Endpoints utilizados
API propia
La API expone los siguientes endpoints bajo el prefijo /api/ventas:
Método	Ruta	Descripción
GET	/api/ventas	Obtiene todas las ventas.
GET	/api/ventas/{id}	Obtiene una venta por su identificador. Devuelve 404 si no existe.
POST	/api/ventas	Registra una venta recibida en el cuerpo JSON.
PUT	/api/ventas/{id}	Actualiza los datos de una venta existente. Devuelve 404 si no existe.
DELETE	/api/ventas/{id}	Elimina una venta existente. Devuelve 404 si no existe.


La aplicación móvil tiene implementadas actualmente llamadas Retrofit para:
- POST /api/ventas: envío de una venta.
- GET /api/ventas: consulta de ventas remotas.
Los endpoints PUT, GET por identificador y DELETE están definidos en el controlador de la API, pero no se observó su consumo desde el servicio Retrofit de la aplicación móvil revisada.
API externa
No se utiliza una API externa de terceros. La comunicación de red identificada corresponde a la API REST propia del proyecto.
4. Configuración y ejecución
Requisitos
- Android Studio y Android SDK compatibles con la configuración del proyecto.
- JDK 21/25 para ejecutar la API.
- Visual Studio Code (o cualquier editor compatible) para abrir el proyecto de la API.
- Emulador Android o dispositivo físico.
4.1 Ejecutar la API desde Visual Studio Code
1. Abrir en Visual Studio Code la carpeta del proyecto de la API (la carpeta que contiene build.gradle.kts y gradlew).
2. Abrir una terminal integrada en esa carpeta.
3. En Windows, ejecutar:
   .\gradlew.bat bootRun
4. Esperar a que Spring Boot indique que inició correctamente. La configuración actual utiliza el puerto 8080.
5. La API queda disponible en http://localhost:8080 desde el equipo donde se ejecuta el servidor.
La configuración actual usa H2 en memoria (jdbc:h2:mem:gestionventasdb), por lo que los datos se reinician al detener la API.
4.2 Ejecutar la aplicación móvil desde Android Studio
1. Abrir Android Studio.
2. Seleccionar Open y elegir la carpeta raíz del proyecto Android (la que contiene settings.gradle.kts).
3. Esperar la sincronización de Gradle.
4. Iniciar un emulador Android o conectar un dispositivo con depuración USB habilitada.
5. Seleccionar el dispositivo y presionar Run.
4.3 Configurar la dirección de la API para el emulador
En el archivo VentaRemoteRepository.kt se encuentra actualmente configurada la dirección:
.baseUrl("http://localhost:8080/")
Si la aplicación se ejecuta en el emulador estándar de Android, localhost apunta al propio emulador y no al computador. Para acceder a la API que corre en el computador, cambiarla por:
.baseUrl("http://10.0.2.2:8080/")
Si se utiliza un teléfono físico, reemplazar 10.0.2.2 por la dirección IP local del computador, asegurándose de que ambos estén en la misma red y que el firewall permita conexiones al puerto 8080.
5. Repositorio y control de versiones
Repositorio GitHub informado por el equipo:

https://github.com/bri0111/GestionVentas








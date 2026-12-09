# SmartBooking (app Android)

Aplicación Android para reservar una sala. Consume la API REST del repositorio
[smartbooking-backend](https://github.com/smartbooking-solutions-scarlata/smartbooking-backend).
Final Libre, Módulo: Programador de Aplicaciones Móviles.

## Funcionalidades

- Splash, Login y Registro (autenticación con JWT).
- Home que varía según el rol (usuario o administrador).
- Reservas: listado, alta, edición, detalle y cancelación con confirmación.
- Perfil con cierre de sesión.
- Usuarios (solo administrador): listado y activar/desactivar usuarios.
- Sala: imagen y video con controles.
- Contacto: email, teléfono y ubicación.

## Entorno de ejecución

- Android Studio Giraffe | 2022.3.1 RC 1
- Gradle versión: 8.0
- compileSdk 33, targetSdk 33, minSdk 21
- Dispositivo probado: Samsung SM-A127M (Android 13)
- Backend Django REST corriendo en la misma red (ver su README)

## Configuración de la URL de la API

La URL del backend no está en el código: se lee de `local.properties`,
archivo que no se versiona. En la raíz del proyecto, crear o editar
`local.properties` y agregar:

```
API_BASE_URL=http://10.0.2.2:8000/
```

- Emulador de Android Studio: `http://10.0.2.2:8000/`
- Celular físico: la IP de la PC en la misma red wifi, por ejemplo
  `http://192.168.X.X:8000/` (reemplazar por la IP real)

## Cómo ejecutar

1. Levantar el backend (ver su README).
2. Abrir el proyecto en Android Studio y esperar el sync de Gradle.
3. Configurar `API_BASE_URL` en `local.properties`.
4. Elegir emulador o dispositivo y presionar Run.

## Usuarios de prueba

Hay una cuenta de usuario y una de administrador cargadas en el backend de
desarrollo. Las credenciales se entregan por separado y no se publican acá.

## Recursos multimedia

La imagen (`sala.jpg`) y el video (`sala_video.mp4`) de la pantalla Sala fueron
generados con inteligencia artificial (ChatGPT, de OpenAI) en diciembre de 2026.
Las personas que aparecen no son reales. Se usan solo como material
ilustrativo de un proyecto académico.

## Datos de contacto de ejemplo

Los datos de la pantalla Contacto (`contacto@smartbooking.example`,
`+54 351 000-0000` y la ubicación) son de ejemplo y no corresponden a datos reales.

## APK

El APK debug firmado se descarga desde la sección Releases del repositorio.
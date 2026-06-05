# Práctica 7 – Aplicación Android con Servicios en la Nube

**Instituto Politécnico Nacional – Escuela Superior de Cómputo**  
Unidad de Aprendizaje: Desarrollo de Aplicaciones Móviles Nativas  
Plan de Estudios: Ingeniería en Sistemas Computacionales / 2020

## Integrantes

| Nombre | Rol |
|--------|-----|
| Karla Sofia Saavedra Mata | Desarrolladora |
| Brian Ricardo Bernal Ramirez | Desarrollador |

---

## Descripción

Aplicación móvil nativa Android que implementa autenticación con Firebase y notificaciones push mediante FCM. Soporta dos tipos de usuarios con diferentes niveles de acceso: **Usuario Normal** y **Administrador**.

---

## Funcionalidades

### Usuario Normal
- Registro e inicio de sesión con Firebase Authentication
- Visualización y edición de información personal
- Recepción de notificaciones push
- Historial de notificaciones recibidas

### Administrador
- Todas las funcionalidades del usuario normal
- Visualización de lista de usuarios registrados
- Envío de notificaciones push a:
  - Un usuario específico
  - Varios usuarios seleccionados
  - Todos los usuarios registrados

---

## Arquitectura y Tecnologías

| Componente | Tecnología |
|------------|------------|
| Lenguaje | Kotlin |
| UI | Material Design 3, ViewBinding |
| Autenticación | Firebase Authentication |
| Base de datos | Cloud Firestore |
| Notificaciones | Firebase Cloud Messaging (FCM) |
| Backend serverless | Firebase Cloud Functions (Node.js 22) |

### Flujo de notificaciones

```
Admin escribe en Firestore
        ↓
Cloud Function (Firestore trigger) detecta nuevo documento
        ↓
Envía push via FCM al dispositivo del destinatario
        ↓
Notificación aparece en barra de estado + se guarda en historial
```

### Estructura Firestore

```
users/
  {uid}/
    uid: string
    name: string
    email: string
    role: "normal" | "admin"
    fcmToken: string

    notifications/
      {notifId}/
        title: string
        body: string
        timestamp: Timestamp
        read: boolean
```

---

## Capturas de Pantalla

### Inicio de Sesión
<img src="screenshots/01_login.png" width="270"/>

### Registro de Usuario Normal
<img src="screenshots/02_registro_usuario.png" width="270"/>

### Pantalla Principal – Usuario Normal
<img src="screenshots/03_home_usuario.png" width="270"/>

### Mi Perfil – Usuario Normal
<img src="screenshots/04_perfil_usuario.png" width="270"/>

### Registro de Administrador
> Se requiere contraseña maestra para crear cuentas de administrador.

<img src="screenshots/06_registro_admin.png" width="270"/>

### Pantalla Principal – Administrador
> El administrador tiene acceso a funciones adicionales.

<img src="screenshots/07_home_admin.png" width="270"/>

### Mi Perfil – Administrador
<img src="screenshots/08_perfil_admin.png" width="270"/>

### Lista de Usuarios Registrados
<img src="screenshots/09_lista_usuarios.png" width="270"/>

### Enviar Notificación – Selección de destinatario
<img src="screenshots/13_enviar_con_destinatario.png" width="270"/>

### Notificación Enviada Exitosamente
<img src="screenshots/11_notificacion_enviada.png" width="270"/>

### Notificación Push recibida en la barra de estado
<img src="screenshots/14_push_notification.png" width="270"/>

### Historial de Notificaciones
<img src="screenshots/12_historial_notificaciones.png" width="270"/>

---

## Configuración del Proyecto

### 1. Prerrequisitos

- Android Studio Hedgehog (2023.1.1) o superior
- JDK 17+
- Node.js 22+
- Firebase CLI: `npm install -g firebase-tools`

### 2. Crear proyecto en Firebase Console

1. Ir a [Firebase Console](https://console.firebase.google.com)
2. Crear nuevo proyecto
3. Habilitar:
   - **Authentication** → método Email/Password
   - **Cloud Firestore** → modo prueba
   - **Cloud Messaging** (FCM)
   - **Cloud Functions** (requiere plan Blaze)

### 3. Conectar la app Android

1. Firebase Console → Configuración del proyecto → Agregar app Android
2. Package name: `mx.ipn.escom.practica7`
3. Descargar `google-services.json` y colocarlo en `app/google-services.json`

### 4. Reglas de Firestore

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == uid;
      match /notifications/{notifId} {
        allow read: if request.auth != null && request.auth.uid == uid;
        allow write: if request.auth != null;
      }
    }
  }
}
```

### 5. Desplegar Cloud Functions

```bash
cd functions
npm install
cd ..
firebase login
firebase use <project-id>
firebase deploy --only functions
```

### 6. Compilar y ejecutar

1. Abrir el proyecto en Android Studio
2. Sync Project with Gradle Files
3. Run → Run 'app'

---

## Contraseña Maestra de Administrador

```
ESCOM_ADMIN_2026
```

---

## Estructura del Proyecto

```
practica7/
├── app/src/main/
│   ├── java/mx/ipn/escom/practica7/
│   │   ├── model/           User.kt, NotificationModel.kt
│   │   ├── adapter/         NotificationsAdapter.kt, UsersAdapter.kt
│   │   ├── service/         FCMService.kt
│   │   ├── SplashActivity.kt
│   │   ├── LoginActivity.kt
│   │   ├── RegisterActivity.kt
│   │   ├── RegisterAdminActivity.kt
│   │   ├── MainActivity.kt
│   │   ├── ProfileActivity.kt
│   │   ├── NotificationsActivity.kt
│   │   ├── SendNotificationActivity.kt
│   │   └── UsersListActivity.kt
│   ├── res/layout/
│   └── AndroidManifest.xml
├── functions/
│   ├── index.js             Cloud Function: Firestore trigger → FCM
│   └── package.json
├── screenshots/
├── firebase.json
└── README.md
```

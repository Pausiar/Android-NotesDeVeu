# NotesdeVeu2 - Aplicación de Notas de Voz

Una aplicación Android completa para grabar, guardar y reproducir notas de voz.

## ✅ Funcionalidades Implementadas

### 🎙️ Grabación de Audio
- **Grabación de alta calidad**: Utiliza MediaRecorder con formato 3GP
- **Interfaz intuitiva**: Botón circular grande para facilitar la grabación
- **Timer en tiempo real**: Muestra la duración de la grabación activa
- **Control visual**: El botón cambia de color durante la grabación

### 📝 Gestión de Notas
- **Títulos personalizables**: Cada nota puede tener un título único
- **Títulos automáticos**: Se genera automáticamente con fecha y hora
- **Almacenamiento seguro**: Las notas se guardan en almacenamiento interno
- **Metadatos completos**: Incluye fecha, hora y duración

### 📱 Interfaz de Usuario
- **Material Design**: Interfaz moderna siguiendo las guías de Google
- **Navegación intuitiva**: Fácil transición entre pantallas
- **Lista organizada**: Las notas se muestran ordenadas por fecha
- **Controles de acción**: Reproducir y eliminar para cada nota

### 🎵 Reproducción de Audio
- **Reproducción directa**: Reproduce las notas desde la lista
- **Feedback visual**: Notificaciones de estado de reproducción
- **Control de reproducción**: Posibilidad de detener la reproducción

### 🗃️ Gestión de Datos
- **Persistencia**: Las notas se guardan permanentemente
- **JSON**: Utiliza Gson para almacenamiento de metadatos
- **Eliminación segura**: Confirmación antes de eliminar notas
- **Archivos físicos**: Gestión automática de archivos de audio

## 🔧 Componentes Técnicos

### Clases Principales
- **MainActivity**: Actividad principal con navegación
- **FirstFragment**: Pantalla de grabación
- **SecondFragment**: Lista de notas guardadas
- **VoiceNote**: Modelo de datos para las notas
- **AudioRecorderManager**: Gestión de grabación y reproducción
- **VoiceNotesManager**: Persistencia de datos
- **VoiceNotesAdapter**: Adaptador para RecyclerView

### Permisos Configurados
- `RECORD_AUDIO`: Para grabación de audio
- `WRITE_EXTERNAL_STORAGE`: Para guardar archivos
- `READ_EXTERNAL_STORAGE`: Para leer archivos guardados

### Dependencias Añadidas
- **Gson**: Para serialización JSON de las notas
- **Material Components**: Para interfaz moderna
- **Navigation Component**: Para navegación entre fragmentos

## 📂 Estructura de Archivos
```
app/src/main/
├── java/com/example/notesdeveu/
│   ├── MainActivity.java
│   ├── FirstFragment.java
│   ├── SecondFragment.java
│   ├── VoiceNote.java
│   ├── AudioRecorderManager.java
│   ├── VoiceNotesManager.java
│   └── VoiceNotesAdapter.java
├── res/
│   ├── layout/
│   │   ├── activity_main.xml
│   │   ├── fragment_first.xml
│   │   ├── fragment_second.xml
│   │   └── item_voice_note.xml
│   └── navigation/
│       └── nav_graph.xml
└── AndroidManifest.xml
```

## 🚀 Cómo Usar la Aplicación

### Grabar una Nota
1. Abre la aplicación
2. Pulsa el botón rojo grande para comenzar la grabación
3. Habla tu mensaje
4. Pulsa el botón verde para detener
5. Ingresa un título para tu nota
6. Pulsa "Guardar"

### Ver y Reproducir Notas
1. Desde la pantalla principal, pulsa "Ver Notas Guardadas"
2. Verás la lista de todas tus notas
3. Pulsa el botón azul "▶" para reproducir una nota
4. Pulsa el botón rojo "🗑" para eliminar una nota

### Navegación
- **Nueva Nota**: Desde la lista, pulsa "Nueva Nota" para volver a grabar
- **Navegación automática**: Los botones te llevan entre las pantallas

## 🔒 Seguridad y Privacidad
- Las grabaciones se almacenan localmente en el dispositivo
- No se envían datos a servidores externos
- Los permisos se solicitan solo cuando son necesarios
- Las notas se pueden eliminar completamente del dispositivo

## 📱 Compatibilidad
- **Android**: Mínimo API 33 (Android 13)
- **Target**: API 36
- **Java**: Versión 11+
- **Gradle**: Versión 8.13

## 🎯 Estado del Proyecto
✅ **COMPLETADO** - La aplicación está totalmente funcional con todas las características principales implementadas.

### Funcionalidades Core ✅
- [x] Grabación de audio
- [x] Guardado de notas
- [x] Lista de notas
- [x] Reproducción de audio
- [x] Eliminación de notas
- [x] Interfaz de usuario completa
- [x] Navegación entre pantallas
- [x] Gestión de permisos
- [x] Persistencia de datos

La aplicación está lista para usar y cumple con todos los requisitos de una aplicación de notas de voz funcional.

# MesaCrítica

Aplicación Android de reseñas de restaurantes para INACAP. La entrega ES3 utiliza Firebase Authentication, Cloud Firestore y Gemini mediante Firebase AI Logic.

## Funciones incluidas

- Registro, inicio, recuperación y cierre de sesión con Firebase Authentication.
- Reseñas privadas por usuario: crear, buscar, filtrar, editar, eliminar, marcar como favorita y contabilizar visitas.
- Perfil con estadísticas y separación de datos entre cuentas.
- Recomendaciones de Gemini basadas exclusivamente en las reseñas de la cuenta activa.
- Validaciones de formulario, manejo de errores de red y reglas de Firestore con acceso por propietario.

## Preparación

1. Abrir el proyecto con JDK 17, Android SDK 35 y el Gradle Wrapper incluido. Sincronizar en Android Studio.
2. Usar el proyecto Firebase configurado en `app/google-services.json`, con autenticación por correo y contraseña, Firestore y Firebase AI Logic habilitados.
3. Publicar exclusivamente las reglas de Firestore con:

   ```powershell
   firebase deploy --only firestore:rules --project mesacriticaapp
   ```

4. Verificar la disponibilidad del modelo indicado en `strings.xml`. Para el emulador de evaluación, App Check de AI Logic debe permitir las solicitudes de prueba; revisar esta configuración antes de distribuir la aplicación.

## Verificación de entrega

Ejecutar desde la raíz:

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

La entrega fue verificada con compilación y lint sin errores, reglas compiladas y publicadas en `mesacriticaapp`, y cinco reseñas de demostración disponibles en la cuenta de evaluación. Las credenciales se entregan únicamente mediante AAI y no se incluyen en GitHub.

## Prueba manual con dos cuentas

- Entrar con una cuenta sin datos y comprobar que el asistente solicita agregar una reseña.
- Guardar cinco reseñas con categorías distintas y buscar por nombre y categoría.
- Comprobar que una reseña nueva comienza con cero visitas; sumar dos, reiniciar la app y verificar la persistencia.
- Editar y eliminar una reseña desde su detalle y comprobar que el cambio se refleja en la lista.
- Probar una pregunta vacía, dos consultas distintas y el comportamiento sin conexión.
- Cerrar sesión y comprobar que una segunda cuenta no puede ver las reseñas de la primera.

La referencia de ES2 corresponde a la etapa anterior del proyecto.

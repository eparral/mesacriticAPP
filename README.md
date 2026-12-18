# MesaCrítica

Aplicación Android de reseñas de restaurantes para INACAP. La versión de la sesión 7 utiliza Firebase Authentication, Cloud Firestore y Gemini mediante Firebase AI Logic.

## Preparación

1. Abrir el proyecto con el JDK compatible con el Android Gradle Plugin del proyecto, SDK 35 y el Gradle Wrapper incluido. Sincronizar en Android Studio.
2. En el proyecto de app/google-services.json habilitar correo y contraseña y crear la base Firestore predeterminada. Publicar firestore.rules en la consola. Si existen otras colecciones, integrar el bloque de visitas y revisar que ninguna regla general permita acceso entre cuentas.
3. Activar Firebase AI Logic con Gemini Developer API y verificar la disponibilidad del modelo indicado en strings.xml. Para el emulador de la evaluación ES3, App Check de AI Logic debe quedar sin aplicación obligatoria; revisar App Check antes de distribuir la aplicación.

## Prueba con dos cuentas

- Crear una cuenta y entrar. Con la lista vacía, consultar al asistente y comprobar que pide agregar una reseña.
- Guardar cinco reseñas con categorías distintas. Buscar una por nombre y categoría. El buscador consulta las reseñas propias en usuarios/{uid}/visitas.
- Guardar una reseña nueva y comprobar el contador inicial de cero. Sumar dos visitas, cerrar y reabrir la app y verificar que se conserva el contador. Abrir su detalle, eliminar y comprobar que no reaparece.
- Probar una pregunta vacía y dos antojos distintos. Al consultar, la app envía a Gemini la pregunta, los nombres, las categorías y los comentarios. Usar datos de prueba sin información personal.
- En modo avión, consultar la IA y verificar que se muestra un mensaje de error sin cerrar la app. Recuperar la conexión y volver a consultar.
- Cerrar sesión y comprobar que otra cuenta no ve las reseñas anteriores.
- Antes de entregar: probar desde un clon limpio, publicar las reglas actualizadas y verificar cinco o más reseñas en una cuenta de prueba creadas desde la app. Entregar las credenciales únicamente en AAI; no incluirlas en GitHub.

La referencia de ES2 corresponde a la etapa anterior del proyecto.

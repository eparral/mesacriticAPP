# MesaCrítica

Aplicación Android de reseñas de restaurantes para INACAP. La versión de la sesión 7 utiliza Firebase Authentication, Cloud Firestore y Gemini mediante Firebase AI Logic.

## Preparación

1. Abrir el proyecto con JDK 17, SDK 35 y Gradle 8.9. Sincronizar en Android Studio.
2. En el proyecto de app/google-services.json habilitar correo y contraseña y crear la base Firestore predeterminada. Publicar firestore.rules en la consola. Si existen otras colecciones, integrar el bloque de visitas y revisar que ninguna regla general permita acceso entre cuentas.
3. Activar Firebase AI Logic con Gemini Developer API y verificar la disponibilidad del modelo indicado en strings.xml. Configurar App Check antes de distribuir la aplicación.

## Prueba con dos cuentas

- Crear una cuenta y entrar. Con la lista vacía, consultar al asistente y comprobar que pide agregar una reseña.
- Guardar cinco reseñas con categorías distintas. Buscar una por nombre y categoría. El buscador consulta las reseñas propias en usuarios/{uid}/visitas.
- Sumar una visita, abrir el detalle y volver a entrar desde otro dispositivo. Verificar que se conserva el contador.
- Probar una pregunta vacía y dos antojos distintos. Al consultar, la app envía a Gemini la pregunta, los nombres, las categorías y los comentarios. Usar datos de prueba sin información personal.
- Cerrar sesión y comprobar que otra cuenta no ve las reseñas anteriores.

La referencia de ES2 corresponde a la etapa anterior del proyecto.

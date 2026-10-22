# Cocina Capital — proyecto integrado

Proyecto Android de Kotlin + Jetpack Compose + Material 3 + MVVM para el caso de intermediación gastronómica.

## Módulos integrados
- **Restaurantes:** alta, validación, catálogo, búsqueda, filtro por promociones y eliminación.
- **Platos:** alta, validación, catálogo, disponibilidad y eliminación.
- **Perfil/Usuarios:** registro de perfiles de prueba, validación básica de correo, listado y eliminación.
- **Persistencia local:** una base Room/SQLite compartida para `usuarios`, `restaurantes` y `plato`, con migración desde la versión 1 del proyecto de platos.
- **Recursos nativos:** acceso a última ubicación conocida (requiere permisos y ubicación activada) y prueba de notificaciones (requiere permiso en Android 13+).
- **Navegación:** barra inferior con cuatro secciones: Locales, Platos, Perfil y Recursos.

## Abrir
1. Descomprime el ZIP.
2. Abre la carpeta raíz `CocinaCapital_Integrado` en Android Studio.
3. Ejecuta **Sync Project with Gradle Files**.
4. Ejecuta en un emulador o dispositivo Android y concede los permisos cuando los solicite.

## KSP y KAPT
Ambos plugins quedan declarados y aplicados. Room usa KSP como procesador para evitar procesar las mismas entidades dos veces. KAPT queda disponible para otros procesadores si la asignatura lo exige.

## Limitaciones que deben tener presentes
- No está integrada aún la API REST Spring Boot mediante Retrofit; este ZIP implementa persistencia local Room.
- Las cuentas son registros de prueba. La contraseña se almacena como texto en la base local; **no usar contraseñas reales**. En un sistema real se requiere autenticación remota y almacenamiento seguro/hash.
- La ubicación usa la última ubicación conocida y puede no devolver coordenadas si el dispositivo/emulador no tiene una ubicación reciente.
- GitHub, Trello y APK firmado release deben completarse/verificarse por separado.
- La compilación completa requiere sincronizar Gradle con internet y disponer del SDK Android 37 compatible con la configuración.


## Cambios visuales incluidos

- Paleta de marca verde gastronómico con tonos neutros y acentos cálidos.
- Restaurantes separado en las pestañas **Explorar** y **Registrar local**, con búsqueda, filtro de promociones, tarjetas y formulario dividido en bloques.
- Platos conserva validación por campo y catálogo con eliminación.
- Perfil usa campos con validación visual, contraseña enmascarada y lista de usuarios en un desplazamiento continuo.
- Formularios y catálogos usan listas desplazables para adaptarse mejor a pantallas pequeñas.

## Prueba visual en emulador

1. Abre esta carpeta en Android Studio y espera a que termine la sincronización de Gradle.
2. Ejecuta la app en un emulador Android con Google APIs o en un dispositivo físico.
3. Prueba las cuatro pestañas inferiores: Locales, Platos, Perfil y Recursos.
4. Registra datos ficticios en cada módulo, cambia de pestaña y vuelve para comprobar que se conservan.
5. En Recursos, prueba los permisos de ubicación y notificaciones. Para probar ubicación, configura una ubicación en los controles extendidos del emulador.

La interfaz y las funciones de recursos están preparadas para demostración; la compilación real debe confirmarse en el equipo con Android Studio porque este entorno no pudo descargar Gradle desde Internet.

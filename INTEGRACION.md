# Integración de Cocina Capital

Este proyecto reúne en una única aplicación los módulos de Restaurantes, Platos y Perfil/Usuarios. Los tres utilizan la misma instancia de Room y comparten navegación inferior. Los recursos nativos están en una pestaña independiente para no reducir el espacio de los formularios y catálogos.

## Prototipo avanzado

El objetivo de esta versión es demostrar navegación, formularios, validaciones, persistencia local, animación y dos recursos nativos (ubicación y notificaciones). No representa todavía una versión comercial final.

## KSP y KAPT

Ambos plugins están declarados en la configuración. Room usa KSP para generar sus implementaciones; no se declara el mismo procesador de Room en KAPT para evitar generar dos veces el mismo código.

## Antes de entregar

- Sincronizar Gradle en Android Studio.
- Ejecutar la app en un emulador y probar las cuatro pestañas.
- Registrar, consultar y eliminar registros en Restaurantes, Platos y Perfil.
- Probar permisos de ubicación y notificaciones.
- Resolver cualquier error que reporte el equipo local.
- Completar GitHub/Trello y la integración con API REST si forma parte del alcance solicitado para la entrega.

La compilación no pudo ejecutarse en el entorno de preparación porque no fue posible descargar Gradle. Por ello, no se afirma que esta versión ya esté validada en un emulador.

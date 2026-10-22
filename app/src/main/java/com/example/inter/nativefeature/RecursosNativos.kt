package com.example.inter.nativefeature

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

@Composable
fun RecursosNativos() {
    val context = LocalContext.current
    var resultado by remember { mutableStateOf("Prueba de ubicación y notificaciones del dispositivo.") }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permisos ->
        if (permisos.values.any { it }) resultado = obtenerUbicacion(context) else resultado = "Permiso de ubicación denegado."
    }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permitido ->
        if (permitido || Build.VERSION.SDK_INT < 33) enviarNotificacion(context, onResult = { resultado = it }) else resultado = "Permiso de notificaciones denegado."
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = {
            val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (fine || coarse) resultado = obtenerUbicacion(context) else locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }, modifier = Modifier.fillMaxWidth()) { Text("Usar ubicación del dispositivo") }
        Button(onClick = {
            if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            else enviarNotificacion(context) { resultado = it }
        }, modifier = Modifier.fillMaxWidth()) { Text("Probar notificación") }
        Text(resultado)
    }
}

@Suppress("MissingPermission")
private fun obtenerUbicacion(context: Context): String {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    if (!fine && !coarse) return "No hay permiso para acceder a la ubicación."
    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val proveedores = manager.getProviders(true)
        val ubicacion = proveedores.mapNotNull { proveedor -> try { manager.getLastKnownLocation(proveedor) } catch (_: SecurityException) { null } }.maxByOrNull { it.time }
        if (ubicacion == null) "No hay ubicación reciente disponible. Activa el GPS y vuelve a intentarlo." else "Ubicación aproximada: ${"%.5f".format(ubicacion.latitude)}, ${"%.5f".format(ubicacion.longitude)}"
    } catch (_: Exception) { "No se pudo obtener la ubicación en este dispositivo." }
}

private fun enviarNotificacion(context: Context, onResult: (String) -> Unit) {
    val channelId = "cocina_capital_promociones"
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) manager.createNotificationChannel(NotificationChannel(channelId, "Promociones gastronómicas", NotificationManager.IMPORTANCE_DEFAULT))
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Cocina Capital")
        .setContentText("Hay promociones gastronómicas para descubrir.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()
    try { NotificationManagerCompat.from(context).notify(1001, notification); onResult("Notificación enviada al dispositivo.") }
    catch (_: SecurityException) { onResult("Android no autorizó mostrar la notificación.") }
}

package com.example.inter.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.inter.model.Usuario
import com.example.inter.viewmodel.UsuarioViewModel

@Composable
fun PerfilScreen(viewModel: UsuarioViewModel) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var errorNombre by remember { mutableStateOf<String?>(null) }
    var errorCorreo by remember { mutableStateOf<String?>(null) }
    var errorContrasena by remember { mutableStateOf<String?>(null) }
    val usuarios by viewModel.usuarios.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()

    LaunchedEffect(mensaje) {
        if (mensaje?.contains("guardado correctamente", ignoreCase = true) == true) {
            nombre = ""; correo = ""; contrasena = ""
            errorNombre = null; errorCorreo = null; errorContrasena = null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tu perfil", style = MaterialTheme.typography.headlineMedium)
                Text("Registra perfiles ficticios para probar la experiencia de Cocina Capital.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Crear usuario de prueba", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it; errorNombre = if (it.isBlank()) "El nombre es obligatorio." else null },
                        label = { Text("Nombre completo *") },
                        isError = errorNombre != null,
                        supportingText = { errorNombre?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    OutlinedTextField(
                        value = correo,
                        onValueChange = { correo = it; errorCorreo = if (it.isNotBlank() && !it.contains('@')) "Ingresa un correo válido." else null },
                        label = { Text("Correo electrónico *") },
                        isError = errorCorreo != null,
                        supportingText = { errorCorreo?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    OutlinedTextField(
                        value = contrasena,
                        onValueChange = { contrasena = it; errorContrasena = if (it.isNotEmpty() && it.length < 4) "Usa al menos 4 caracteres para esta demostración." else null },
                        label = { Text("Contraseña de prueba *") },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = errorContrasena != null,
                        supportingText = { errorContrasena?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth(), singleLine = true
                    )
                    Button(onClick = {
                        errorNombre = if (nombre.isBlank()) "El nombre es obligatorio." else null
                        errorCorreo = if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) "Ingresa un correo válido." else null
                        errorContrasena = if (contrasena.length < 4) "Usa al menos 4 caracteres para esta demostración." else null
                        if (errorNombre == null && errorCorreo == null && errorContrasena == null) {
                            viewModel.insertarUsuario(nombre, correo, contrasena)
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Guardar usuario") }
                    mensaje?.let {
                        Text(it, color = if (it.contains("correctamente", true) || it.contains("eliminado", true)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    }
                    Text("Nota: usa solo datos ficticios. La contraseña se guarda localmente sin cifrado en este prototipo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { Text("Usuarios registrados (${usuarios.size})", style = MaterialTheme.typography.titleLarge) }
        if (usuarios.isEmpty()) item { Text("Todavía no hay usuarios registrados.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(usuarios, key = { it.id }) { usuario -> UsuarioCard(usuario) { viewModel.eliminarUsuario(usuario) } }
    }
}

@Composable
private fun UsuarioCard(usuario: Usuario, onEliminar: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(usuario.nombre, style = MaterialTheme.typography.titleMedium)
                Text(usuario.correo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onEliminar) { Text("Eliminar") }
        }
    }
}

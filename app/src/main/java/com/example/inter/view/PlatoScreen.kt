package com.example.inter.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.inter.viewmodel.PlatoViewModel

@Composable
fun PlatoScreen(viewModel: PlatoViewModel) {
    val estado by viewModel.estado.collectAsState()
    val platos by viewModel.platos.collectAsState()
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Gestión de platos", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(estado.nombre, viewModel::onNombreChange, label = { Text("Nombre del plato *") }, isError = estado.errores.nombre != null, supportingText = { estado.errores.nombre?.let { Text(it) } }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(estado.descripcion, viewModel::onDescripcionChange, label = { Text("Descripción *") }, isError = estado.errores.descripcion != null, supportingText = { estado.errores.descripcion?.let { Text(it) } }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(estado.precio, viewModel::onPrecioChange, label = { Text("Precio *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), isError = estado.errores.precio != null, supportingText = { estado.errores.precio?.let { Text(it) } }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(estado.disponible, viewModel::onDisponibleChange); Text("Disponible en el menú") }
        Button(onClick = viewModel::guardarPlato, modifier = Modifier.fillMaxWidth()) { Text("Guardar plato") }
        estado.mensaje?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
        Text("Platos registrados (${platos.size})", style = MaterialTheme.typography.titleLarge)
        if (platos.isEmpty()) Text("Todavía no hay platos registrados.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            items(platos, key = { it.id }) { plato ->
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(plato.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(plato.descripcion)
                            Text("Precio: \$${"%.0f".format(plato.precio)} · ${if (plato.disponible) "Disponible" else "No disponible"}")
                        }
                        TextButton(onClick = { viewModel.eliminarPlato(plato) }) { Text("Eliminar") }
                    }
                }
            }
        }
    }
}

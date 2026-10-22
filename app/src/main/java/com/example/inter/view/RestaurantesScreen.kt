package com.example.inter.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.inter.model.Restaurante
import com.example.inter.viewmodel.RestauranteViewModel

@Composable
fun RestaurantesScreen(viewModel: RestauranteViewModel) {
    val restaurantes by viewModel.restaurantes.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    var pestaña by remember { mutableIntStateOf(0) }
    var busqueda by remember { mutableStateOf("") }
    var soloPromociones by remember { mutableStateOf(false) }

    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var menuDestacado by remember { mutableStateOf("") }
    var promocion by remember { mutableStateOf("") }
    var precioPromocion by remember { mutableStateOf("") }
    var experiencia by remember { mutableStateOf("") }

    LaunchedEffect(mensaje) {
        if (mensaje?.contains("guardado correctamente", ignoreCase = true) == true) {
            nombre = ""; categoria = ""; direccion = ""; telefono = ""
            descripcion = ""; menuDestacado = ""; promocion = ""; precioPromocion = ""; experiencia = ""
            pestaña = 0
        }
    }

    val filtrados = restaurantes.filter { r ->
        listOf(r.nombre, r.categoria, r.direccion, r.descripcion, r.menuDestacado)
            .any { it.contains(busqueda.trim(), ignoreCase = true) } &&
            (!soloPromociones || r.promocion.isNotBlank())
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("Sabores para descubrir", style = MaterialTheme.typography.headlineMedium)
            Text("Encuentra locales, revisa sus menús y descubre promociones.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        TabRow(selectedTabIndex = pestaña) {
            Tab(selected = pestaña == 0, onClick = { pestaña = 0 }, text = { Text("Explorar") }, icon = { Icon(Icons.Filled.Search, contentDescription = null) })
            Tab(selected = pestaña == 1, onClick = { pestaña = 1 }, text = { Text("Registrar local") }, icon = { Icon(Icons.Filled.AddBusiness, contentDescription = null) })
        }

        mensaje?.let {
            Text(
                text = it,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                color = if (it.contains("correctamente", true) || it.contains("eliminado", true)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (pestaña == 0) {
            Column(Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar por nombre, categoría o dirección") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    singleLine = true
                )
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${filtrados.size} locales", style = MaterialTheme.typography.titleMedium)
                    FilterChip(selected = soloPromociones, onClick = { soloPromociones = !soloPromociones }, label = { Text("Con promociones") })
                }
                if (filtrados.isEmpty()) {
                    Column(Modifier.fillMaxWidth().padding(28.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (restaurantes.isEmpty()) "Todavía no hay restaurantes" else "No encontramos resultados", style = MaterialTheme.typography.titleMedium)
                        Text(if (restaurantes.isEmpty()) "Registra un local desde la pestaña Registrar local." else "Prueba con otra búsqueda o desactiva el filtro de promociones.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (restaurantes.isEmpty()) OutlinedButton(onClick = { pestaña = 1 }) { Text("Registrar primer local") }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtrados, key = { it.id }) { restaurante ->
                            AnimatedVisibility(visible = true, enter = fadeIn() + slideInVertically()) {
                                RestauranteCard(restaurante) { viewModel.eliminarRestaurante(restaurante) }
                            }
                        }
                    }
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Información del restaurante", style = MaterialTheme.typography.titleLarge)
                        Text("Los campos con * son obligatorios.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre del local *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(categoria, { categoria = it }, label = { Text("Categoría gastronómica *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(direccion, { direccion = it }, label = { Text("Dirección *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono de contacto") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                        OutlinedTextField(descripcion, { descripcion = it }, label = { Text("Descripción del local *") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        OutlinedTextField(menuDestacado, { menuDestacado = it }, label = { Text("Menú destacado") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Promoción y experiencia", style = MaterialTheme.typography.titleLarge)
                        OutlinedTextField(promocion, { promocion = it }, label = { Text("Promoción (opcional)") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        OutlinedTextField(precioPromocion, { precioPromocion = it }, label = { Text("Precio promocional") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                        OutlinedTextField(experiencia, { experiencia = it }, label = { Text("Experiencia culinaria") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        Button(onClick = {
                            viewModel.guardarRestaurante(nombre, categoria, direccion, telefono, descripcion, menuDestacado, promocion, precioPromocion, experiencia)
                        }, modifier = Modifier.fillMaxWidth()) { Text("Guardar restaurante") }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun RestauranteCard(restaurante: Restaurante, onEliminar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(restaurante.nombre, style = MaterialTheme.typography.titleLarge)
            Text(restaurante.categoria, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            HorizontalDivider()
            Text("Dirección: ${restaurante.direccion}", style = MaterialTheme.typography.bodyMedium)
            if (restaurante.telefono.isNotBlank()) Text("Contacto: ${restaurante.telefono}", style = MaterialTheme.typography.bodyMedium)
            Text(restaurante.descripcion, style = MaterialTheme.typography.bodyMedium)
            if (restaurante.menuDestacado.isNotBlank()) Text("Menú destacado: ${restaurante.menuDestacado}")
            if (restaurante.promocion.isNotBlank()) {
                Text("Promoción: ${restaurante.promocion}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
                if (restaurante.precioPromocion > 0) Text("Precio promocional: $${"%.0f".format(restaurante.precioPromocion)}", style = MaterialTheme.typography.titleMedium)
            }
            if (restaurante.experiencia.isNotBlank()) Text("Experiencia: ${restaurante.experiencia}", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEliminar) { Text("Eliminar local") }
            }
        }
    }
}

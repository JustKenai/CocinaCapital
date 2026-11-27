
package com.example.inter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SetMeal
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inter.model.AppDatabase
import com.example.inter.nativefeature.RecursosNativos
import com.example.inter.repository.PlatoRepository
import com.example.inter.repository.RestauranteRepository
import com.example.inter.repository.UsuarioRepository
import com.example.inter.ui.theme.InterTheme
import com.example.inter.view.LoginScreen
import com.example.inter.view.RecuperarContrasenaScreen
import com.example.inter.view.RegistroScreen
import com.example.inter.view.PerfilScreen
import com.example.inter.view.PlatoScreen
import com.example.inter.view.RestaurantesScreen
import com.example.inter.viewmodel.PlatoViewModel
import com.example.inter.viewmodel.PlatoViewModelFactory
import com.example.inter.viewmodel.RestauranteViewModel
import com.example.inter.viewmodel.RestauranteViewModelFactory
import com.example.inter.viewmodel.UsuarioViewModel
import com.example.inter.viewmodel.UsuarioViewModelFactory

private enum class Seccion(val titulo: String) {
    RESTAURANTES("Restaurantes"),
    PLATOS("Platos"),
    PERFIL("Perfil"),
    RECURSOS("Recursos")
}

private enum class PantallaAcceso {
    LOGIN,
    REGISTRO,
    RECUPERAR,
    APP
}

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            InterTheme {

                val db = remember {
                    AppDatabase.getDatabase(applicationContext)
                }

                val restauranteVM: RestauranteViewModel = viewModel(
                    factory = RestauranteViewModelFactory(
                        RestauranteRepository(db.restauranteDao())
                    )
                )

                val platoVM: PlatoViewModel = viewModel(
                    factory = PlatoViewModelFactory(
                        PlatoRepository(db.platoDao())
                    )
                )

                val usuarioVM: UsuarioViewModel = viewModel(
                    factory = UsuarioViewModelFactory(
                        UsuarioRepository(db.usuarioDao())
                    )
                )

                var pantalla by remember {
                    mutableStateOf(PantallaAcceso.LOGIN)
                }

                var seccion by remember {
                    mutableStateOf(Seccion.RESTAURANTES)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),

                    topBar = {
                        if (pantalla == PantallaAcceso.APP) {
                            TopAppBar(
                                title = {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            "Cocina Capital",
                                            style = MaterialTheme.typography.titleLarge
                                        )
                                        Text(
                                            "Descubre sabores y promociones",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            )
                        }
                    },

                    bottomBar = {
                        if (pantalla == PantallaAcceso.APP) {
                            NavigationBar {

                                NavigationBarItem(
                                    selected = seccion == Seccion.RESTAURANTES,
                                    onClick = {
                                        seccion = Seccion.RESTAURANTES
                                    },
                                    icon = {
                                        Icon(
                                            Icons.Filled.Restaurant,
                                            contentDescription = "Restaurantes"
                                        )
                                    },
                                    label = { Text("Locales") }
                                )

                                NavigationBarItem(
                                    selected = seccion == Seccion.PLATOS,
                                    onClick = {
                                        seccion = Seccion.PLATOS
                                    },
                                    icon = {
                                        Icon(
                                            Icons.Filled.SetMeal,
                                            contentDescription = "Platos"
                                        )
                                    },
                                    label = { Text("Platos") }
                                )

                                NavigationBarItem(
                                    selected = seccion == Seccion.PERFIL,
                                    onClick = {
                                        seccion = Seccion.PERFIL
                                    },
                                    icon = {
                                        Icon(
                                            Icons.Filled.AccountCircle,
                                            contentDescription = "Perfil"
                                        )
                                    },
                                    label = { Text("Perfil") }
                                )

                                NavigationBarItem(
                                    selected = seccion == Seccion.RECURSOS,
                                    onClick = {
                                        seccion = Seccion.RECURSOS
                                    },
                                    icon = {
                                        Icon(
                                            Icons.Filled.LocationOn,
                                            contentDescription = "Recursos"
                                        )
                                    },
                                    label = { Text("Recursos") }
                                )
                            }
                        }
                    }

                ) { padding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {

                        when (pantalla) {

                            PantallaAcceso.LOGIN -> {
                                LoginScreen(
                                    viewModel = usuarioVM,
                                    onLoginExitoso = {
                                        seccion = Seccion.RESTAURANTES
                                        pantalla = PantallaAcceso.APP
                                        usuarioVM.limpiarMensaje()
                                    },
                                    onIrARegistro = {
                                        usuarioVM.limpiarMensaje()
                                        pantalla = PantallaAcceso.REGISTRO
                                    },
                                    onIrARecuperar = {
                                        usuarioVM.limpiarMensaje()
                                        pantalla = PantallaAcceso.RECUPERAR
                                    }
                                )
                            }

                            PantallaAcceso.REGISTRO -> {
                                RegistroScreen(
                                    viewModel = usuarioVM,
                                    onRegistroExitoso = {
                                        pantalla = PantallaAcceso.LOGIN
                                    },
                                    onVolverLogin = {
                                        pantalla = PantallaAcceso.LOGIN
                                    }
                                )
                            }

                            PantallaAcceso.RECUPERAR -> {
                                RecuperarContrasenaScreen(
                                    viewModel = usuarioVM,
                                    onVolverLogin = {
                                        pantalla = PantallaAcceso.LOGIN
                                    }
                                )
                            }

                            PantallaAcceso.APP -> {
                                when (seccion) {

                                    Seccion.RESTAURANTES ->
                                        RestaurantesScreen(restauranteVM)

                                    Seccion.PLATOS ->
                                        PlatoScreen(platoVM)

                                    Seccion.PERFIL ->
                                        PerfilScreen(usuarioVM)

                                    Seccion.RECURSOS ->
                                        RecursosScreen()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecursosScreen() {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            "Recursos del dispositivo",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            "Funciones demostrativas del prototipo. Puedes probar los permisos y ver la respuesta del dispositivo.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            )
        ) {
            Column(
                Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Ubicación y notificaciones",
                    style = MaterialTheme.typography.titleLarge
                )

                HorizontalDivider()

                RecursosNativos()
            }
        }

        Text(
            "Nota: la ubicación puede no estar disponible si el emulador no tiene una ubicación configurada. En el emulador, abre los controles extendidos y define una ubicación de prueba.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

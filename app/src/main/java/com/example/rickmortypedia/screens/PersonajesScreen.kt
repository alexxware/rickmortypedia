package com.example.rickmortypedia.screens

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.example.rickmortypedia.model.Personaje
import com.example.rickmortypedia.ui.theme.BlackTransparent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonajesScreen(
    modifier: Modifier = Modifier,
    viewModel: PersonajesViewModel = hiltViewModel(),
    navigateToDetails: (Int) -> Unit
) {
    val stateViewModel by viewModel.state.collectAsState()
    //estado para el lazyColumn
    val listState = rememberLazyGridState()
    val isScrollUp = remember { mutableStateOf(true) }
    //estado para evitar multiples llamadas a la api para cargar la siguiente pagina
    val isLoadingNextPage by viewModel.isLoading.collectAsState()

    val heightHeader = if(isScrollUp.value) 90.dp else 0.dp
    val heightAnimated by animateDpAsState(targetValue = heightHeader, animationSpec = tween(durationMillis = 500))

    val isNetworkAvailable by viewModel.isNetworkAvailable.collectAsState() // Obtener el estado de la red

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.height(heightAnimated).padding(top = 10.dp, bottom = 5.dp),
                title = { Text("Rick and Morty") },
                actions = { IconButton(onClick = {} ) { Icon(imageVector = Icons.Filled.Search, contentDescription = "Search") }}
            )
        }
    ) { values ->
        if(stateViewModel.isEmpty()){
            // Pantalla de carga inicial (solo si hay red y no hay datos aún)
            Box(modifier = Modifier.fillMaxSize().padding(values), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(200.dp),
                modifier = Modifier.fillMaxSize().padding(values),
                state = listState
            ) {
                items(stateViewModel, key = ({ personaje -> personaje.id })) { personaje ->
                    PersonajeGridItem(personaje = personaje) {
                        navigateToDetails(personaje.id)
                    }
                }
                if(isLoadingNextPage){
                    item {
                        Box(
                            modifier = modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }

    }

    //observamos el estado del lazyColumn para cargar mas items
    val rachedBottom: Boolean by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val visibleItemsInfo = layoutInfo.visibleItemsInfo
            if(layoutInfo.totalItemsCount == 0){
                false
            } else {
                val lastVisibleItem = visibleItemsInfo.lastOrNull()
                // Se considera "cerca del final" si el último ítem visible
                // es uno de los últimos N ítems de la lista total.
                val buffer = 1 //cargar cuando queden 3 items para el final
                //la condicion dice que si el ultimo item visible es el ultimo item de la lista menos el buffer
                lastVisibleItem != null && (lastVisibleItem.index >= layoutInfo.totalItemsCount - 1 - buffer)
            }
        }
    }

    LaunchedEffect(rachedBottom, isNetworkAvailable) {
        if(rachedBottom && isNetworkAvailable){
            viewModel.loadNextPage()
        }
    }

    LaunchedEffect(listState) {
        // Al lanzar este efecto, guardamos el índice del primer ítem visible en ese momento.
        // Por ejemplo: si no has hecho scroll, debería ser 0.
        var previousIndex = listState.firstVisibleItemIndex

        // También guardamos el offset de scroll del ítem en píxeles (p. ej. cuánto se desplazó desde arriba)
        var previousScrollOffset = listState.firstVisibleItemScrollOffset

        // Este flag se usa para ignorar la primera emisión del snapshotFlow.
        // ¿Por qué? Porque al inicializar la lista y cargar datos, snapshotFlow dispara un valor,
        // y no queremos que eso haga que tu top bar se oculte.
        var firstEmission = true

        // snapshotFlow observa cambios en la combinación (index, offset) del scroll.
        // Cada vez que cambia el índice del primer ítem visible O su offset de desplazamiento,
        // este flow emite un nuevo par (index, offset).
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }
            // collect recoge cada nueva emisión (index, offset).
            .collect { (index, offset) ->

                if (firstEmission) {
                    // Si es la primera vez que recibimos datos del snapshotFlow,
                    // NO actualizamos isScrollUp (así la top bar sigue visible).
                    // Simplemente marcamos que ya procesamos la primera emisión.
                    firstEmission = false
                } else {
                    // Aquí procesamos todos los cambios de scroll posteriores.
                    // La lógica es:
                    // - Si el índice no ha cambiado, entonces miramos si el offset disminuyó (scroll hacia arriba).
                    // - Si el índice cambió, significa que saltaste de ítem, así que comparamos el índice anterior con el nuevo.
                    isScrollUp.value = if (index == previousIndex) {
                        offset < previousScrollOffset
                    } else {
                        index < previousIndex
                    }
                }

                // Actualizamos los valores anteriores con los valores actuales,
                // para poder compararlos en la próxima emisión.
                previousIndex = index
                previousScrollOffset = offset
            }
    }

}

@Composable
private fun PersonajeGridItem(
    personaje: Personaje,
    navigateToDetails: () -> Unit
) {
    val brush = Brush.verticalGradient(
        listOf<Color>(
            Color.Transparent,
            Color.Transparent,
            BlackTransparent
        )
    )
    Card(
        modifier = Modifier
            .height(200.dp)
            .width(100.dp)
            .padding(8.dp)
            .clickable{
                navigateToDetails()
            },
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        )
    ) {
        //contenedor
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
        ){
            //imagen
            SubcomposeAsyncImage(
                model = personaje.image,
                contentDescription = personaje.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds,
                loading = {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp)
                        )
                    }
                },
                success = { SubcomposeAsyncImageContent() },
                error = {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.DarkGray), // Fondo para indicar error
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Error", color = Color.White)
                        // Podrías poner un Icono de error aquí también
                    }
                }
            )
            //degradado
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(brush),

            ) { }
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (personaje.status){
                    "Alive" -> {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.Green)
                        )
                    }
                    "Dead" -> {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.Red)

                        )
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color.Yellow)

                        )
                    }
                }

                Spacer(Modifier.width(8.dp))
                Text(
                    text = personaje.status,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}
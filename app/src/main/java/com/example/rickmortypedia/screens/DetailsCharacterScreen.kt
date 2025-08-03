package com.example.rickmortypedia.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.ChildFriendly
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Transgender
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent

@Composable
fun DetailsCharacterScreen(
    modifier: Modifier = Modifier,
    idCharacter: Int,
    viewModel: DetailsCharacterViewModel = hiltViewModel()
) {
    val personaje by viewModel.personaje.collectAsState()
    CharacterItem(
        name = personaje?.name ?: "",
        status = personaje?.status ?: "",
        image = personaje?.image ?: "",
        especie = personaje?.species ?: "",
        genero = personaje?.gender ?: "",
        origen = personaje?.origin?.name ?: "",
        ubicacion = personaje?.location?.name ?: "",
        type = personaje?.type ?: "",
    )
}

@Composable
private fun CharacterItem(
    name: String,
    status: String,
    image: String,
    especie: String,
    genero: String,
    origen: String,
    ubicacion: String,
    type: String = ""
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .weight(1f)
                .align(Alignment.CenterHorizontally),
            colors = CardDefaults.cardColors(
                containerColor = Color.Transparent
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    //imagen Asincrona
                    SubcomposeAsyncImage(
                        model = image,
                        contentDescription = name,
                        modifier = Modifier.size(150.dp).clip(CircleShape),
                        contentScale = ContentScale.FillBounds,
                        loading = {
                            Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center){
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        },
                        success = { SubcomposeAsyncImageContent() },
                        error = {
                            Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center){
                                CircularProgressIndicator(
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(text = name, fontSize = 24.sp)
                    Spacer(modifier = Modifier.size(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color.Green)
                        )

                        Spacer(modifier = Modifier.size(5.dp))
                        Text(text = status, fontSize = 18.sp)
                    }
                }
            }

        }

        Spacer(modifier = Modifier.size(10.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 35.dp)
                .weight(1f),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 5.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(10.dp)
            ) {
                ItemDetail(text = especie, icon = Icons.Filled.Accessibility)
                ItemDetail(text = genero, icon = Icons.Filled.Transgender)
                ItemDetail(text = origen, icon = Icons.Filled.ChildFriendly)
                ItemDetail(text = ubicacion, icon = Icons.Filled.LocationOn)
                //implementar si existe type
                if (type.isNotEmpty()) {
                    ItemDetail(text = type, icon = Icons.Filled.Info)
                }
            }
        }
    }
}

@Composable
fun ItemDetail(text: String, icon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 5.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(5.dp)
            ) {
                Icon(imageVector = icon, contentDescription = icon.name)
            }
            Spacer(Modifier.width(10.dp))
            Text(text = text, fontSize = 16.sp)
        }
    }
}


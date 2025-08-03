package com.example.rickmortypedia.navigation

import kotlinx.serialization.Serializable

@Serializable
object Home

@Serializable
data class Details(val idCharacter: Int)

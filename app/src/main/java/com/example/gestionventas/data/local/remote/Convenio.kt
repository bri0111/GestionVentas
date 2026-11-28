package com.example.gestionventas.data.local.remote

import com.google.gson.annotations.SerializedName

data class Convenio(
    @SerializedName("id") val id: Int,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("tipo") val tipo: String

)
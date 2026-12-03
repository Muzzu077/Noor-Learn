package com.noorlearn.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProphetDto(
    val id: Int = 0,
    val name: String = "",
    @SerialName("arabic_name") val arabicName: String = "",
    val period: String = "",
    val summary: String = "",
    @SerialName("moral_lesson") val moralLesson: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("audio_url") val audioUrl: String = ""
)

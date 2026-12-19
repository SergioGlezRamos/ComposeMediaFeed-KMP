package com.composemediafeed.feature.comments

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheetProperties

/** Hoja con los iconos del sistema claros, para abrirla sobre un vídeo oscuro. */
@OptIn(ExperimentalMaterial3Api::class)
internal expect fun darkSheetProperties(): ModalBottomSheetProperties

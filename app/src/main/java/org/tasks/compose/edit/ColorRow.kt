package org.tasks.compose.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.tasks.compose.CATEGORIAS
import org.tasks.compose.Categoria

/**
 * Fila de color para escoger la categoria del recordatorio, con la paleta de su Calendario.
 * La categoria se guarda como etiqueta, sin tocar la base ni la sincronizacion.
 */
@Composable
fun ColorRow(
    seleccionada: Categoria?,
    onSelect: (Categoria) -> Unit,
) {
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CATEGORIAS.forEach { categoria ->
                val elegida = seleccionada?.nombre == categoria.nombre
                Box(
                    modifier = Modifier
                        .size(if (elegida) 32.dp else 28.dp)
                        .background(Color(categoria.color), CircleShape)
                        .then(
                            if (elegida) {
                                Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelect(categoria) },
                )
            }
        }
        val texto = seleccionada?.let { "Instinct lo eligió: ${it.nombre}" } ?: "Instinct lo eligió: ninguna"
        Text(
            text = texto,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

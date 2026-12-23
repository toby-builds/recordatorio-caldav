package org.tasks.compose

import androidx.compose.ui.graphics.Color
import org.tasks.data.entity.TagData

/**
 * Paleta de categorias de Recordatorio Maiz, la misma de su Calendario.
 *
 * La categoria de una tarea se guarda como una etiqueta (tag) con ese nombre y ese color,
 * asi no hay que tocar la base ni la sincronizacion.
 */
data class Categoria(val nombre: String, val color: Long)

val CATEGORIAS = listOf(
    Categoria("Fútbol", 0xFFC2414F),
    Categoria("Eventos", 0xFF4CD964),
    Categoria("Festivos", 0xFFF5D06B),
    Categoria("Salud", 0xFF7E57C2),
    Categoria("Personal", 0xFF4DA3FF),
    Categoria("Finanzas", 0xFFFF7F5C),
)

/** Devuelve la categoria si esa etiqueta es una de las nuestras (por nombre o por color). */
fun categoriaDe(nombre: String?): Categoria? {
    val limpio = nombre?.trim() ?: return null
    return CATEGORIAS.firstOrNull { it.nombre.equals(limpio, ignoreCase = true) }
}

fun categoriaDeTag(tag: TagData?): Categoria? = tag?.let { categoriaDe(it.name) }

fun categoriaDeColor(color: Int?): Categoria? {
    if (color == null || color == 0) return null
    val rgb = color or 0xFF000000.toInt()
    return CATEGORIAS.firstOrNull { it.color.toInt() == rgb }
}

fun Categoria.composeColor(): Color = Color(color)

/** Color puro de la categoria, o el de prioridad si la tarea no tiene categoria. */
fun colorDeCategoria(categoria: Categoria?, prioridad: Color): Color =
    categoria?.composeColor() ?: prioridad

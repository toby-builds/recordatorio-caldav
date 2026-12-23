# Diseno de Recordatorio Maiz (pendiente de aplicar)

Referencia elegida por Toby (23 dic 2026): **Reminder Mate** (GPL-3.0, github.com/qspapps-com/ReminderMate2).
Es solo la ropa exterior; no se aplica hasta que el lo pida (paso 3).

## Copiar tal cual

- Lista limpia, sin tarjetas: cuadrito a la izquierda, titulo grande, hora a la derecha, descripcion
  debajo del titulo en gris.
- Pantalla de crear: titulo, descripcion, dos botones (fecha y hora) y el desplegable de repeticiones.
- Repeticiones del desplegable: ninguna, minuto, por hora, diario, dias laborables, fines de semana,
  y mas abajo semanal, mensual, anual.

## No copiar

- El azul clarito de los botones de fecha y hora ("ese cambio de tonalidad"): en la nuestra, neutro tipo Apple.

## Dos fallos de ellos que en la nuestra tienen que estar bien

1. Al escoger fecha no dejaba establecerla ("No se puede establecer un recordatorio en el pasado" con la
   fecha de hoy). En la nuestra se puede escoger cualquier dia, incluido hoy; la validacion solo avisa si
   de verdad es pasado.
2. Agregar al desplegable de repeticiones una opcion **Personalizar** para escoger los dias de la semana.

## Color del recordatorio (Toby, 23 dic 2026 15:47)

- Al crear el recordatorio se puede escoger color, con su paleta de siempre: futbol, personal,
  salud, finanzas, festivos.
- En modo claro ese color se ve como una nubecita pequena detras del titulo, no como tarjeta ni
  pintando la fila entera: baja opacidad, esquinas redondeadas, y el texto en su contraste normal
  (quiere la letra un poco mas oscura que en el ejemplo que mostro).
- El Calendario no se toca: esto es solo para Recordatorio Maiz.

# PvP Hitbox – Minecraft 1.21.11 (Fabric)

Mod solo de cliente. Necesita **Fabric API** para 1.21.11.

## Funciones

- **Hitboxes** de jugadores (blanco), perlas (morado), cargas de viento (cian) y flechas (amarillo). Nada más.
- **Rojo al recibir daño:** el jugador que recibe daño se pone rojo (contorno rojo + relleno rojo translúcido que se desvanece).
- **Sonido de crítico:** suena un "tik" corto cada vez que pegas un crítico. Si no suena, fue un golpe normal.
- **Anti-knockback:** reduce el empuje de golpes y explosiones (cristales, anchors, cargas de viento). Por defecto te quedas con 60% horizontal y 40% vertical.

## Sin teclas

No tiene teclas para activar o desactivar: las hitboxes, el rojo, el tik y el anti-knockback están siempre activos.

## Comandos

- `/hb` – ver la configuración
- `/hb hitbox on|off`, `/hb jugadores|perlas|viento|flechas on|off`
- `/hb rojo on|off`
- `/hb tik on|off`, `/hb tik volumen 0.0-2.0`
- `/hb kb on|off`, `/hb kb <horizontal 0-100> <vertical 0-100>` (porcentaje del knockback que sí recibes; 0 = nada)

Todo se guarda en `.minecraft/config/pvphitbox.json` (ahí también cambias colores y grosor de línea).

## Compilar

JDK 21 y luego `gradlew build`. El jar sale en `build/libs/`.

⚠️ Reducir el knockback es detectable por los anticheats de muchos servidores y puede darte ban.

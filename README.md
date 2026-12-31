# MyDisks

Mod para Minecraft 1.16.5 con Fabric que añade discos de música personalizados.
Cada disco se define con una carpeta, un archivo `disc.json`, un audio `.ogg` y, opcionalmente, una portada `.png`.

## Instalación

1. Instala Fabric Loader 0.11.6 o superior para Minecraft 1.16.5 y la Fabric API 0.42.0+1.16.
2. Descarga `MyDisks-1.0.0.jar` desde la página de Releases de este repositorio.
3. Copia el JAR a `.minecraft/mods/`.
4. Inicia Minecraft una vez. El mod crea automáticamente las carpetas necesarias.

## Añadir discos

Los discos se leen de:

```
.minecraft/config/mydisks/discs/<nombre-de-la-carpeta>/
```

Dentro de cada carpeta van estos archivos:

```
disc.json      (obligatorio)
musica.ogg     (obligatorio, el nombre debe coincidir con "sound")
portada.png    (opcional, el nombre debe coincidir con "cover")
```

Ejemplo de `disc.json`:

```json
{
  "id": "mi_cancion",
  "title": "Mi canción",
  "artist": "Nombre del artista",
  "sound": "musica.ogg",
  "cover": "portada.png"
}
```

### Campos de disc.json

| Campo    | Obligatorio | Descripción |
|----------|-------------|-------------|
| `id`     | Sí | Identificador interno. Solo letras minúsculas sin acentos, números y `_`. Debe ser único. |
| `sound`  | Sí | Nombre del archivo de audio dentro de la misma carpeta. Debe ser OGG válido. |
| `title`  | No | Título que se muestra en el juego. Si falta, se usa el `id`. |
| `artist` | No | Artista que se muestra junto al título. |
| `cover`  | No | Nombre del archivo PNG de portada. Si falta o no cumple los requisitos, se usa una textura por defecto. |

## Requisitos de los archivos

### Audio (`sound`)

- Formato **OGG Vorbis** (`.ogg`). No sirven MP3, WAV ni Opus.
- Cualquier duración. Se reproduce en streaming.
- Mono o estéreo.

### Portada (`cover`)

- Formato **PNG** (`.png`).
- **Cuadrada**: el ancho y el alto deben ser iguales.
- Tamaño **potencia de dos** entre **16 y 256 píxeles**: 16×16, 32×32, 64×64, 128×128 o 256×256.
- **Recomendado: 16×16** o 32×32, que es el estilo de textura de los objetos de Minecraft.
- Se admiten píxeles transparentes (canal alfa).

Si una portada no cumple estos requisitos, el mod avisa en el log (`logs/latest.log`) y usa la textura por defecto.
Si un audio no es un OGG válido, la carpeta del disco se omite por completo.

## Qué hace el mod al arrancar

1. Lee todas las carpetas de `config/mydisks/discs/` y valida cada `disc.json`.
2. Registra un disco por cada entrada válida, con su sonido y su objeto en el juego.
3. Genera automáticamente el resource pack `MyDisks Generated` en `.minecraft/resourcepacks/`. Contiene los sonidos, las texturas de portada y las traducciones.
4. Activa ese resource pack y recarga los recursos.

No edites la carpeta `MyDisks Generated`: se borra y se vuelve a crear en cada inicio.

Los discos aparecen en la pestaña **MyDisks** del inventario creativo y se pueden colocar en las jukeboxes vanilla.

## Compilación

El proyecto se compila con Gradle 7.6.4 y JDK 17:

```
gradle clean build
```

El JAR resultante está en `build/libs/MyDisks-1.0.0.jar`.

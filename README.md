# MyDisks

Mod para Minecraft 1.16.5 con Fabric que añade discos de música personalizados.
Cada disco se define con una carpeta, un archivo `disc.json`, un audio `.ogg` y, opcionalmente, una portada `.png`.

## Instalación

1. Instala Fabric Loader 0.11.6 o superior para Minecraft 1.16.5.
   **La Fabric API 0.42.0+1.16 también es obligatoria.** Sin ella el juego no arranca: aparecerá el error `Mod 'MyDisks' requires any version of fabric-api, which is missing`.
2. Descarga `MyDisks-1.0.0.jar` desde la página de Releases de este repositorio.
3. Copia el JAR a `.minecraft/mods/`.
4. Inicia Minecraft una vez. El mod crea automáticamente las carpetas necesarias.

## Añadir discos

Los discos se leen de:

```
.minecraft/config/mydisks/discs/<nombre-de-la-carpeta>/
```

Crea la carpeta del disco **antes** de iniciar el juego. Los discos se leen solo al arrancar: si añades o cambias uno, tienes que cerrar Minecraft y volver a abrirlo.

Dentro de cada carpeta van estos archivos. Los nombres deben coincidir exactamente, incluidas las mayúsculas y la extensión:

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
- **Lo que importa es el tamaño en píxeles.** La resolución en ppi (72, 300, etc.) no afecta.

**Cómo crearla en Photoshop:**
1. **Archivo > Nuevo**: ancho y alto iguales, por ejemplo 16 px y 16 px.
2. Dibuja la portada. Si partes de una imagen grande, usa **Imagen > Tamaño de imagen**, desmarca "Restringir proporciones" si hace falta, pon el mismo valor en ancho y alto y elige **Remuestreo: Vecino más próximo** para mantener los píxeles nítidos.
3. **Archivo > Guardar como** y elige formato **PNG** (no JPG).

**Errores habituales:**
- Tamaño no cuadrado (por ejemplo 16×20) o no potencia de dos (por ejemplo 24×24 o 500×500).
- Tamaño mayor de 256 px (por ejemplo 512×512).
- Archivo con extensión `.png` que en realidad es un JPG. Vuelve a guardarlo como PNG.

Si una portada no cumple estos requisitos, el mod avisa en el log (`logs/latest.log`) y usa la textura por defecto.
Si un audio no es un OGG válido, la carpeta del disco se omite por completo.

## Qué hace el mod al arrancar

1. Si no existen, crea los discos predeterminados `noemtreuenaldiari` y `mebegutelcervell` en `config/mydisks/discs/`. Si una carpeta ya existe, no se toca; si la borras, se vuelve a crear al arrancar.
2. Lee todas las carpetas de `config/mydisks/discs/` y valida cada `disc.json`.
3. Registra un disco por cada entrada válida, con su sonido y su objeto en el juego.
4. Genera automáticamente el resource pack `MyDisks Generated` en `.minecraft/resourcepacks/`. Contiene los sonidos, las texturas de portada y las traducciones.
5. Activa ese resource pack y recarga los recursos.

No edites la carpeta `MyDisks Generated`: se borra y se vuelve a crear en cada inicio.

Los discos aparecen en la pestaña **MyDisks** del inventario creativo y se pueden colocar en las jukeboxes vanilla.

## Solución de problemas

**El disco no aparece en el juego.** Abre `logs/latest.log` y busca las líneas de MyDisks:

| Mensaje en el log | Qué hacer |
|-------------------|-----------|
| `Skipping <carpeta>: no disc.json found` | El archivo no se llama exactamente `disc.json`. En Windows es muy común que se llame `disc.json.txt` o `prueba.json`. Activa **Vista > Mostrar > Extensiones de nombre de archivo** en el Explorador y renómbralo. |
| `Skipping <id>: sound file '<archivo>' is missing or is not a valid OGG file` | El campo `sound` de `disc.json` no coincide con el nombre del archivo de audio, o el archivo no es un OGG real. Renómbralo o cambia el campo. |
| `Skipping <carpeta>: invalid disc.json` | El JSON tiene un error de sintaxis, por ejemplo una coma de más o unas comillas mal cerradas. |
| `Disc <id>: cover '<archivo>' is not a valid PNG` | La portada no cumple los requisitos. El disco se registra igualmente, con textura por defecto. |
| `Registered disc '<id>'` | Correcto: el disco está registrado. Búscalo en la pestaña **MyDisks** del inventario creativo. |

**Comprobaciones rápidas:**
- ¿Has reiniciado Minecraft después de crear o cambiar el disco?
- ¿La carpeta del disco está directamente dentro de `config/mydisks/discs/`?
- ¿`disc.json` y el audio están dentro de esa carpeta, no en una subcarpeta?

## Configuración

El archivo `config/mydisks/config.json` controla si MyDisks activa su paquete de recursos:

```json
{
  "enable_resource_pack": true
}
```

- **La primera vez** que arranca el juego, MyDisks pregunta si quieres activar el paquete de recursos. Tu respuesta se guarda en este archivo y no vuelve a preguntar.
- **`true`**: el paquete se activa automáticamente al arrancar.
- **`false`**: el paquete se genera, pero no se activa. Para usarlo, actívalo a mano en *Opciones > Paquetes de recursos*.

El paquete se genera siempre en `.minecraft/resourcepacks/MyDisks Generated`, tanto si lo activas como si no. Sin él, los discos no tienen portada ni suenan.

## Estado de las pruebas

- Probado en un perfil de Minecraft 1.16.5 con Fabric Loader y Fabric API 0.42.0+1.16, en un solo jugador.
- **No probado en multijugador ni en servidores dedicados.** Si lo usas en un servidor, el paquete de recursos debe estar activo en el cliente de cada jugador para que los discos tengan portada y sonido.

## Copyright y responsabilidad

- **Código:** licencia MIT (ver `LICENSE`). Autor: horacio-lrn.
- **Música de los discos predeterminados:** Lluqueet. Se distribuye con permiso de su autor y no está cubierta por la licencia MIT.
- MyDisks es un mod que **no incluye música con copyright de terceros**. Los discos predeterminados (`noemtreuenaldiari` y `mebegutelcervell`) son obras de Lluqueet, que tiene derecho a distribuirlas.
- **Cada persona que añada discos es responsable de la música que use.** Solo debes usar audio que hayas creado tú o sobre el que tengas licencia o permiso para usar y distribuir, por ejemplo música con licencia Creative Commons o de dominio público.
- Los autores de MyDisks **no se hacen responsables** del contenido que los usuarios añadan a la carpeta `config/mydisks/discs/`, ni de las consecuencias de usar música sin derechos.
- Si compartes un disco con otras personas (por ejemplo, en un servidor o en una descarga), asegúrate de tener derecho a hacerlo.

Este texto es informativo y no constituye asesoramiento legal.

## Compilación

El proyecto se compila con Gradle 7.6.4 y JDK 17:

```
gradle clean build
```

El JAR resultante está en `build/libs/MyDisks-1.0.0.jar`.

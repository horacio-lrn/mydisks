<p align="center">
  <img src="docs/logo.png" alt="MyDisks logo" width="200">
</p>

# MyDisks

A Minecraft 1.16.5 Fabric mod that adds custom music discs.
Each disc is a folder with a `disc.json` file, an `.ogg` audio file and, optionally, a `.png` cover.

<p align="center">
  <img src="docs/screenshot.png" alt="MyDisks discs in the creative inventory and a jukebox in game" width="720">
</p>

## Installation

1. Install Fabric Loader 0.11.6 or newer for Minecraft 1.16.5.
   **Fabric API 0.42.0+1.16 is also required.** Without it the game will not start and shows the error `Mod 'MyDisks' requires any version of fabric-api, which is missing`.
2. Download `MyDisks-1.0.0.jar` from the [Releases](https://github.com/horacio-lrn/mydisks/releases) page of this repository.
3. Copy the JAR to `.minecraft/mods/`.
4. Start Minecraft once. The mod creates the folders it needs automatically.

## Adding discs

Discs are read from:

```
.minecraft/config/mydisks/discs/<folder-name>/
```

Create the disc folder **before** starting the game. Discs are only read at startup: if you add or change one, close Minecraft and open it again.

Each folder contains these files. File names must match exactly, including capitals and the extension:

```
disc.json      (required)
song.ogg       (required, the name must match "sound")
cover.png      (optional, the name must match "cover")
```

Example `disc.json`:

```json
{
  "id": "my_song",
  "title": "My Song",
  "artist": "Artist name",
  "sound": "song.ogg",
  "cover": "cover.png"
}
```

### disc.json fields

| Field    | Required | Description |
|----------|----------|-------------|
| `id`     | Yes | Internal identifier. Only lowercase letters without accents, digits and `_`. Must be unique. |
| `sound`  | Yes | File name of the audio file in the same folder. Must be a valid OGG file. |
| `title`  | No | Title shown in the game. If missing, the `id` is used. |
| `artist` | No | Artist shown next to the title. |
| `cover`  | No | File name of the PNG cover. If missing or invalid, a default texture is used. |

## File requirements

### Audio (`sound`)

- **OGG Vorbis** format (`.ogg`). MP3, WAV and Opus are not supported.
- Any length. It is streamed.
- Mono or stereo.

### Cover (`cover`)

- **PNG** format (`.png`).
- **Square**: width and height must be equal.
- **Power-of-two size** between **16 and 256 pixels**: 16×16, 32×32, 64×64, 128×128 or 256×256.
- **Recommended: 16×16** or 32×32, which matches the texture style of Minecraft items.
- Transparent pixels (alpha channel) are supported.
- Only the pixel size matters. The print resolution (72 ppi, 300 ppi, etc.) has no effect.

**How to make one in Photoshop:**
1. **File > New**: same width and height, for example 16 px by 16 px.
2. Draw the cover. If you start from a large image, use **Image > Image Size**, untick "Constrain Proportions" if needed, enter the same value for width and height, and choose **Resample: Nearest Neighbor** to keep the pixels sharp.
3. **File > Save As** and choose **PNG** format (not JPG).

**Common mistakes:**
- Non-square size (for example 16×20) or not a power of two (for example 24×24 or 500×500).
- Size larger than 256 px (for example 512×512).
- A file named `.png` that is really a JPG. Save it again as PNG.

If a cover does not meet these requirements, the mod logs a warning in `logs/latest.log` and uses the default texture.
If an audio file is not a valid OGG, the whole disc folder is skipped.

## What the mod does on startup

1. If they do not exist, it creates the default discs `noemtreuenaldiari` and `mebegutelcervell` in `config/mydisks/discs/`. Existing folders are never changed; if you delete one, it is recreated on the next start.
2. Reads every folder in `config/mydisks/discs/` and validates each `disc.json`.
3. Registers one disc for each valid entry, with its sound and its item in the game.
4. Generates the resource pack `MyDisks Generated` in `.minecraft/resourcepacks/`. It contains the disc sounds, cover textures and translations.
5. Enables that resource pack and reloads resources.

Do not edit the `MyDisks Generated` folder: it is overwritten on each start.

Discs appear in the **MyDisks** tab of the creative inventory and can be placed in vanilla jukeboxes. The tab also contains a jukebox item that uses the vanilla jukebox block.

## Troubleshooting

**A disc does not appear in the game.** Open `logs/latest.log` and look for the MyDisks lines:

| Log message | What to do |
|-------------|------------|
| `Skipping <folder>: no disc.json found` | The file is not named exactly `disc.json`. On Windows it is common to end up with `disc.json.txt` or `song.json`. In Explorer, enable **View > Show > File name extensions** and rename it. |
| `Skipping <id>: sound file '<file>' is missing or is not a valid OGG file` | The `sound` field in `disc.json` does not match the audio file name, or the file is not a real OGG. Rename the file or change the field. |
| `Skipping <folder>: invalid disc.json` | The JSON has a syntax error, for example an extra comma or unclosed quotes. |
| `Disc <id>: cover '<file>' is not a valid PNG` | The cover does not meet the requirements. The disc is still registered, using the default texture. |
| `Registered disc '<id>'` | Correct: the disc is registered. Find it in the **MyDisks** tab of the creative inventory. |

**Quick checks:**
- Did you restart Minecraft after creating or changing the disc?
- Is the disc folder directly inside `config/mydisks/discs/`?
- Are `disc.json` and the audio file directly inside that folder, not in a subfolder?

## Configuration

The file `config/mydisks/config.json` controls whether MyDisks enables its resource pack:

```json
{
  "enable_resource_pack": true
}
```

- **The first time** the game starts, MyDisks asks whether you want to enable the resource pack. Your answer is saved in this file and you are not asked again.
- **`true`**: the pack is enabled automatically on startup.
- **`false`**: the pack is generated but not enabled. To use it, enable it manually in *Options > Resource Packs*.

The pack is always generated in `.minecraft/resourcepacks/MyDisks Generated`, whether or not it is enabled. Without it, discs have no cover and no sound.

## Test status

- Tested on a Minecraft 1.16.5 profile with Fabric Loader and Fabric API 0.42.0+1.16, in single player.
- **Not tested in multiplayer or on dedicated servers.** If you use it on a server, the resource pack must be enabled on each player's client for discs to have covers and sound.

## Copyright and responsibility

- **Code:** MIT License (see `LICENSE`). Author: horacio-lrn.
- **Music of the default discs:** Lluqueet. It is distributed with the permission of its author and is not covered by the MIT License.
- MyDisks **does not include third-party copyrighted music**. The default discs (`noemtreuenaldiari` and `mebegutelcervell`) are works by Lluqueet, who has the right to distribute them.
- **Each person who adds discs is responsible for the music they use.** Only use audio that you created yourself or that you have a license or permission to use and distribute, for example Creative Commons or public domain music.
- The authors of MyDisks are **not responsible** for content that users add to `config/mydisks/discs/`, or for the consequences of using music without the necessary rights.
- If you share a disc with other people (for example on a server or in a download), make sure you have the right to do so.

This text is for information only and does not constitute legal advice.

## Building

The project is built with Gradle 7.6.4 and JDK 17:

```
gradle clean build
```

The resulting JAR is in `build/libs/MyDisks-1.0.0.jar`.

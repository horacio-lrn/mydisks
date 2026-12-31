package com.mydisks;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import net.minecraft.item.Item;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.mydisks.MyDisks.LOGGER;
import static com.mydisks.MyDisks.MOD_ID;

/**
 * Scans config/mydisks/discs/&lt;folder&gt;/disc.json at startup and registers one
 * music disc item (plus its sound event) for every valid entry.
 */
public final class DiscLoader {
    private static final Gson GSON = new Gson();
    private static final Pattern ID_PATTERN = Pattern.compile("[a-z0-9_]+");
    private static final int MAX_COMPARATOR = 15;
    private static final int MAX_COVER_SIZE = 256;
    private static final byte[] OGG_MAGIC = {'O', 'g', 'g', 'S'};
    private static final byte[] PNG_MAGIC = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private static final List<LoadedDisc> LOADED = new ArrayList<>();

    private DiscLoader() {
    }

    /** Fields read from disc.json. Missing optional fields stay null. */
    static final class DiscJson {
        String id;
        String title;
        String artist;
        String sound;
        String cover;
    }

    public static final class LoadedDisc {
        public final Identifier identifier;
        public final String title;
        public final String artist;
        public final Path soundFile;
        public final Path coverFile;
        public final MusicDiscItem item;

        LoadedDisc(Identifier identifier, String title, String artist,
                   Path soundFile, Path coverFile, MusicDiscItem item) {
            this.identifier = identifier;
            this.title = title;
            this.artist = artist;
            this.soundFile = soundFile;
            this.coverFile = coverFile;
            this.item = item;
        }
    }

    public static List<LoadedDisc> getLoaded() {
        return Collections.unmodifiableList(LOADED);
    }

    public static void loadAll(Path root) {
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            LOGGER.error("Could not create discs folder {}", root, e);
            return;
        }

        List<Path> folders = new ArrayList<>();
        try (Stream<Path> children = Files.list(root)) {
            children.filter(Files::isDirectory).sorted().forEach(folders::add);
        } catch (IOException e) {
            LOGGER.error("Could not list discs folder {}", root, e);
            return;
        }

        for (Path folder : folders) {
            try {
                loadOne(folder);
            } catch (RuntimeException e) {
                LOGGER.error("Unexpected error loading disc folder {}", folder, e);
            }
        }
    }

    /** True when the file starts with the given signature bytes. */
    static boolean hasMagic(Path file, byte[] magic) {
        try (InputStream in = Files.newInputStream(file)) {
            byte[] head = new byte[magic.length];
            new DataInputStream(in).readFully(head);
            return Arrays.equals(head, magic);
        } catch (IOException e) {
            return false;
        }
    }

    /**
     * A cover is valid when it is a PNG, square, between 16 and 256 pixels
     * on each side, and its size is a power of two (16, 32, 64, 128 or 256).
     */
    static boolean isValidCover(Path file) {
        try (InputStream in = Files.newInputStream(file)) {
            byte[] head = new byte[24];
            new DataInputStream(in).readFully(head);
            if (!Arrays.equals(Arrays.copyOf(head, PNG_MAGIC.length), PNG_MAGIC)) {
                return false;
            }
            ByteBuffer dims = ByteBuffer.wrap(head, 16, 8);
            int width = dims.getInt();
            int height = dims.getInt();
            return width == height
                    && width >= 16
                    && width <= MAX_COVER_SIZE
                    && Integer.bitCount(width) == 1;
        } catch (IOException e) {
            return false;
        }
    }

    private static void loadOne(Path folder) {
        Path jsonFile = folder.resolve("disc.json");
        if (!Files.isRegularFile(jsonFile)) {
            LOGGER.warn("Skipping {}: no disc.json found", folder.getFileName());
            return;
        }

        DiscJson data;
        try (Reader reader = Files.newBufferedReader(jsonFile, StandardCharsets.UTF_8)) {
            data = GSON.fromJson(reader, DiscJson.class);
        } catch (IOException | JsonParseException e) {
            LOGGER.error("Skipping {}: invalid disc.json ({})", folder.getFileName(), e.getMessage());
            return;
        }

        if (data == null || data.id == null || !ID_PATTERN.matcher(data.id).matches()) {
            LOGGER.error("Skipping {}: 'id' is required and may only contain a-z, 0-9 and _",
                    folder.getFileName());
            return;
        }
        if (data.sound == null || data.sound.isEmpty()) {
            LOGGER.error("Skipping {}: 'sound' (an .ogg file name) is required", data.id);
            return;
        }

        Path soundFile = folder.resolve(data.sound);
        if (!Files.isRegularFile(soundFile) || !hasMagic(soundFile, OGG_MAGIC)) {
            LOGGER.error("Skipping {}: sound file '{}' is missing or is not a valid OGG file", data.id, data.sound);
            return;
        }

        Path coverFile = null;
        if (data.cover != null && !data.cover.isEmpty()) {
            Path candidate = folder.resolve(data.cover);
            if (isValidCover(candidate)) {
                coverFile = candidate;
            } else {
                LOGGER.warn("Disc {}: cover '{}' is not a valid PNG (square, 16-256 px, power of two); using default texture",
                        data.id, data.cover);
            }
        }

        Identifier identifier = new Identifier(MOD_ID, data.id);
        if (Registry.ITEM.containsId(identifier)) {
            LOGGER.error("Skipping {}: an item with this id is already registered", data.id);
            return;
        }

        SoundEvent sound = Registry.register(Registry.SOUND_EVENT, identifier, new SoundEvent(identifier));
        int comparator = (LOADED.size() % MAX_COMPARATOR) + 1;
        MusicDiscItem item = Registry.register(
                Registry.ITEM,
                identifier,
                new CustomDiscItem(comparator, sound,
                        new Item.Settings().maxCount(1).group(MyDisks.DISC_GROUP)));

        String title = data.title != null ? data.title : data.id;
        String artist = data.artist != null ? data.artist : "";
        LOADED.add(new LoadedDisc(identifier, title, artist, soundFile, coverFile, item));
        LOGGER.info("Registered disc '{}' ({} - {})", data.id, artist, title);
    }
}

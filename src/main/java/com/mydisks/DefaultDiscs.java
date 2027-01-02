package com.mydisks;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.mydisks.MyDisks.LOGGER;

/**
 * Ships a few ready-to-use discs inside the JAR. On startup each one is copied
 * into config/mydisks/discs/ if its folder does not exist yet. Folders that
 * already exist are never touched, so edits made by the user are kept.
 */
public final class DefaultDiscs {
    private static final String RESOURCE_ROOT = "/mydisks_defaults/";
    private static final String[] DISC_IDS = {"amanecer", "ritmo_pixel", "noche_estrellada"};
    private static final String[] FILES = {"disc.json", "musica.ogg"};

    private DefaultDiscs() {
    }

    public static void extractMissing(Path discsRoot) {
        for (String id : DISC_IDS) {
            Path target = discsRoot.resolve(id);
            if (Files.exists(target)) {
                continue;
            }
            try {
                Files.createDirectories(target);
                for (String file : FILES) {
                    copyResource(RESOURCE_ROOT + id + "/" + file, target.resolve(file));
                }
                LOGGER.info("Created default disc folder '{}'", id);
            } catch (IOException | IllegalStateException e) {
                LOGGER.error("Could not create default disc folder '{}'", id, e);
            }
        }
    }

    private static void copyResource(String resource, Path target) throws IOException {
        try (InputStream in = DefaultDiscs.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing bundled resource " + resource);
            }
            Files.copy(in, target);
        }
    }
}

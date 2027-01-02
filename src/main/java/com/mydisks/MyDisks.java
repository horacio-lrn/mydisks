package com.mydisks;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.itemgroup.FabricItemGroupBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.registry.Registry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;

public class MyDisks implements ModInitializer {
    public static final String MOD_ID = "mydisks";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    /** Folder where each custom disc lives: config/mydisks/discs/&lt;name&gt;/disc.json */
    public static final Path DISCS_DIR = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(MOD_ID)
            .resolve("discs");

    /** Creative inventory tab that holds every custom disc. */
    public static final ItemGroup DISC_GROUP = FabricItemGroupBuilder
            .create(new Identifier(MOD_ID, "discs"))
            .icon(() -> new ItemStack(Items.MUSIC_DISC_CAT))
            .build();

    @Override
    public void onInitialize() {
        registerJukebox();
        LOGGER.info("MyDisks starting, scanning {}", DISCS_DIR);
        DefaultDiscs.extractMissing(DISCS_DIR);
        DiscLoader.loadAll(DISCS_DIR);
        LOGGER.info("MyDisks registered {} custom disc(s)", DiscLoader.getLoaded().size());
    }

    /**
     * Adds a jukebox item to the MyDisks tab. It places the vanilla jukebox
     * block, so it behaves exactly like the vanilla one; the original stays in
     * its own tab as well.
     */
    private static void registerJukebox() {
        Registry.register(
                Registry.ITEM,
                new Identifier(MOD_ID, "jukebox"),
                new BlockItem(Blocks.JUKEBOX, new Item.Settings().group(DISC_GROUP)));
    }
}

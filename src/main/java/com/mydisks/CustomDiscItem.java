package com.mydisks;

import net.minecraft.item.Item;
import net.minecraft.item.MusicDiscItem;
import net.minecraft.sound.SoundEvent;

/**
 * A music disc whose sound comes from a MyDisks disc folder.
 * Vanilla's MusicDiscItem constructor is protected, so this subclass exposes it.
 */
public class CustomDiscItem extends MusicDiscItem {
    public CustomDiscItem(int comparatorValue, SoundEvent sound, Item.Settings settings) {
        super(comparatorValue, sound, settings);
    }
}

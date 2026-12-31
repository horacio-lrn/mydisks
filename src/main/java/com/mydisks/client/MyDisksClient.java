package com.mydisks.client;

import com.mydisks.DiscLoader;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;

public class MyDisksClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client ->
                ResourcePackGenerator.generateAndEnable(client, DiscLoader.getLoaded()));
    }
}

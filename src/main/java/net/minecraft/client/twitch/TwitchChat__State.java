package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TwitchChat__State {
    UNINITIALIZED,
    INITIALIZING,
    INITIALIZED,
    SHUTTING_DOWN;
}


package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TwitchChat__ChannelState {
    CREATED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING,
    DISCONNECTED;
}


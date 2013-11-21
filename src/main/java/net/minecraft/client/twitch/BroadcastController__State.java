package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum BroadcastController__State {
    UNINITIALIZED,
    INITIALIZED,
    AUTHENTICATING,
    AUTHENTICATED,
    LOGGING_IN,
    LOGGED_IN,
    FINDING_INGEST_SERVER,
    RECEIVED_INGEST_SERVERS,
    READY_TO_BROADCAST,
    STARTING,
    BROADCASTING,
    STOPPING,
    PAUSED,
    INGEST_TESTING;
}


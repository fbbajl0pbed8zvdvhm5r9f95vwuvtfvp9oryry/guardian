package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_1921 {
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


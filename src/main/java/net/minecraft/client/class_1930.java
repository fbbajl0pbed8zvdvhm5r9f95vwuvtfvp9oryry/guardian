package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum class_1930 {
    UNINITALIZED,
    STARTING,
    CONNECTING_TO_SERVER,
    TESTING_SERVER,
    DONE_TESTING_SERVER,
    FINISHED,
    CANCELLING,
    CANCELLED,
    FAILED;
}


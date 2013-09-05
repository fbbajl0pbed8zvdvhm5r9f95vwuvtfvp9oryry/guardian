package net.minecraft.client.realms.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum RealmsServerState {
    CLOSED,
    OPEN,
    ADMIN_LOCK;
}


package net.minecraft.world.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface PlayerRideableJumping {
    @Environment(EnvType.CLIENT)
    void onPlayerJump(int jumpPower);

    boolean canJump();

    void handleStartJump(int jumpPower);

    void handleStopJump();
}


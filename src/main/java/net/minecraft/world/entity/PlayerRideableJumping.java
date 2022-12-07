package net.minecraft.world.entity;

import net.minecraft.world.entity.player.Player;

public interface PlayerRideableJumping extends PlayerRideable {
    void onPlayerJump(int jumpPower);

    boolean canJump(Player player);

    void handleStartJump(int jumpPower);

    void handleStopJump();

    default int getJumpCooldown() {
        return 0;
    }
}


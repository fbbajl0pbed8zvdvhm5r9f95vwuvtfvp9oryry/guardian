package net.minecraft;

import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.server.PlayerManager;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;

class class_4966 implements WorldBorderListener {
    class_4966(PlayerManager var1) {
        this.field_11787 = var1;
    }

    @Override
    public void onSizeChange(WorldBorder var1, double var2) {
        this.field_11787.sendToAll(new WorldBorderS2CPacket(var1, class_2582.SET_SIZE));
    }

    @Override
    public void onInterpolateSize(WorldBorder var1, double var2, double var4, long var6) {
        this.field_11787.sendToAll(new WorldBorderS2CPacket(var1, class_2582.LERP_SIZE));
    }

    @Override
    public void onCenterChanged(WorldBorder var1, double var2, double var4) {
        this.field_11787.sendToAll(new WorldBorderS2CPacket(var1, class_2582.SET_CENTER));
    }

    @Override
    public void onWarningTimeChanged(WorldBorder var1, int var2) {
        this.field_11787.sendToAll(new WorldBorderS2CPacket(var1, class_2582.SET_WARNING_TIME));
    }

    @Override
    public void onWarningBlocksChanged(WorldBorder var1, int var2) {
        this.field_11787.sendToAll(new WorldBorderS2CPacket(var1, class_2582.SET_WARNING_BLOCKS));
    }

    @Override
    public void onDamagePerBlockChanged(WorldBorder var1, double var2) {
    }

    @Override
    public void onSafeZoneChanged(WorldBorder var1, double var2) {
    }
}


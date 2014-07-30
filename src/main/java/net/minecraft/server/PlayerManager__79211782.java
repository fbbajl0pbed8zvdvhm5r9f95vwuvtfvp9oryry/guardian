package net.minecraft.server;

import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket__Type;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;

class PlayerManager__79211782 implements WorldBorderListener {
    PlayerManager__79211782(PlayerManager var1) {
        this.f_89308682 = var1;
    }

    @Override
    public void onSizeChanged(WorldBorder var1, double var2) {
        this.f_89308682.sendPacket(new WorldBorderS2CPacket(var1, WorldBorderS2CPacket__Type.SET_SIZE));
    }

    @Override
    public void onSizeChanged(WorldBorder var1, double var2, double var4, long var6) {
        this.f_89308682.sendPacket(new WorldBorderS2CPacket(var1, WorldBorderS2CPacket__Type.LERP_SIZE));
    }

    @Override
    public void onCenterChanged(WorldBorder var1, double var2, double var4) {
        this.f_89308682.sendPacket(new WorldBorderS2CPacket(var1, WorldBorderS2CPacket__Type.SET_CENTER));
    }

    @Override
    public void onWarningTimeChanged(WorldBorder var1, int var2) {
        this.f_89308682.sendPacket(new WorldBorderS2CPacket(var1, WorldBorderS2CPacket__Type.SET_WARNING_TIME));
    }

    @Override
    public void onWarningBlocksChanged(WorldBorder var1, int var2) {
        this.f_89308682.sendPacket(new WorldBorderS2CPacket(var1, WorldBorderS2CPacket__Type.SET_WARNING_BLOCKS));
    }

    @Override
    public void onDamagePerBlockChanged(WorldBorder var1, double var2) {
    }

    @Override
    public void onSafeZoneChanged(WorldBorder var1, double var2) {
    }
}


package net.minecraft.server;

import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;

class PlayerManager__79211782 implements WorldBorderListener {
    PlayerManager__79211782(PlayerManager var1) {
        this.f_89308682 = var1;
    }

    @Override
    public void onSizeChanged(WorldBorder var1, double var2) {
        this.f_89308682.sendPacket(new WorldBorderS2CPacket(var2));
    }

    @Override
    public void onSizeChanged(WorldBorder var1, double var2, double var4, int var6) {
        this.f_89308682.sendPacket(new WorldBorderS2CPacket(var2, var4, var6));
    }

    @Override
    public void onCenterChanged(WorldBorder var1, double var2, double var4) {
        this.f_89308682.sendPacket(new WorldBorderS2CPacket(var2, var4));
    }
}


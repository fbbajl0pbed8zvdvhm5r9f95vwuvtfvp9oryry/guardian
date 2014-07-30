package net.minecraft.server.world;

import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;

class ReadOnlyServerWorld__22209305 implements WorldBorderListener {
    ReadOnlyServerWorld__22209305(ReadOnlyServerWorld var1) {
        this.f_98050200 = var1;
    }

    @Override
    public void onSizeChanged(WorldBorder var1, double var2) {
        this.f_98050200.getWorldBorder().setSize(var2);
    }

    @Override
    public void onSizeChanged(WorldBorder var1, double var2, double var4, long var6) {
        this.f_98050200.getWorldBorder().setSize(var2, var4, var6);
    }

    @Override
    public void onCenterChanged(WorldBorder var1, double var2, double var4) {
        this.f_98050200.getWorldBorder().setCenter(var2, var4);
    }

    @Override
    public void onWarningTimeChanged(WorldBorder var1, int var2) {
        this.f_98050200.getWorldBorder().setWarningTime(var2);
    }

    @Override
    public void onWarningBlocksChanged(WorldBorder var1, int var2) {
        this.f_98050200.getWorldBorder().setWarningDistance(var2);
    }

    @Override
    public void onDamagePerBlockChanged(WorldBorder var1, double var2) {
        this.f_98050200.getWorldBorder().setDamagePerBlock(var2);
    }

    @Override
    public void onSafeZoneChanged(WorldBorder var1, double var2) {
        this.f_98050200.getWorldBorder().setSafeZone(var2);
    }
}


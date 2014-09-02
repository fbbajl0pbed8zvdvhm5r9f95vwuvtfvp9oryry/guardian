package net.minecraft;

import net.minecraft.world.MultiServerWorld;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.border.WorldBorderListener;

class class_4941 implements WorldBorderListener {
    class_4941(MultiServerWorld var1) {
        this.field_11758 = var1;
    }

    @Override
    public void onSizeChange(WorldBorder var1, double var2) {
        this.field_11758.getWorldBorder().setSize(var2);
    }

    @Override
    public void onInterpolateSize(WorldBorder var1, double var2, double var4, long var6) {
        this.field_11758.getWorldBorder().interpolateSize(var2, var4, var6);
    }

    @Override
    public void onCenterChanged(WorldBorder var1, double var2, double var4) {
        this.field_11758.getWorldBorder().setCenter(var2, var4);
    }

    @Override
    public void onWarningTimeChanged(WorldBorder var1, int var2) {
        this.field_11758.getWorldBorder().setWarningTime(var2);
    }

    @Override
    public void onWarningBlocksChanged(WorldBorder var1, int var2) {
        this.field_11758.getWorldBorder().setWarningBlocks(var2);
    }

    @Override
    public void onDamagePerBlockChanged(WorldBorder var1, double var2) {
        this.field_11758.getWorldBorder().setDamagePerBlock(var2);
    }

    @Override
    public void onSafeZoneChanged(WorldBorder var1, double var2) {
        this.field_11758.getWorldBorder().setSafeZone(var2);
    }
}


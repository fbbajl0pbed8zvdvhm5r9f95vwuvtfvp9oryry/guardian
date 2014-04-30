package net.minecraft.world.dimension;

import net.minecraft.world.border.WorldBorder;

class NetherDimension__3030911 extends WorldBorder {
    NetherDimension__3030911(NetherDimension var1) {
        this.f_0496389 = var1;
    }

    @Override
    public double getCenterX() {
        return super.getCenterX() / 8.0;
    }

    @Override
    public double getCenterZ() {
        return super.getCenterZ() / 8.0;
    }

    @Override
    public double getLerpSize() {
        return super.getLerpSize() / 8.0;
    }
}


package net.minecraft.world.dimension;

import net.minecraft.world.border.WorldBorder;

class NetherDimension__80633447 extends WorldBorder {
    NetherDimension__80633447(NetherDimension var1) {
        this.f_68786762 = var1;
    }

    @Override
    public double getLerpSize() {
        return super.getLerpSize() / 8.0;
    }
}


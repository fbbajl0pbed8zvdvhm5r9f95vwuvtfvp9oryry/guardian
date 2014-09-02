package net.minecraft;

import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.dimension.TheNetherDimension;

class class_4685 extends WorldBorder {
    class_4685(TheNetherDimension var1) {
        this.field_9959 = var1;
    }

    @Override
    public double getCenterX() {
        return super.getCenterX() / 8.0;
    }

    @Override
    public double getCenterZ() {
        return super.getCenterZ() / 8.0;
    }
}


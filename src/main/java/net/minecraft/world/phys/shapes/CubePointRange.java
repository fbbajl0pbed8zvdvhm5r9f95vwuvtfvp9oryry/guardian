package net.minecraft.world.phys.shapes;

import it.unimi.dsi.fastutil.doubles.AbstractDoubleList;

public class CubePointRange extends AbstractDoubleList {
    private final int parts;

    CubePointRange(int parts) {
        this.parts = parts;
    }

    @Override
    public double getDouble(int value) {
        return (double)value / this.parts;
    }

    @Override
    public int size() {
        return this.parts + 1;
    }
}


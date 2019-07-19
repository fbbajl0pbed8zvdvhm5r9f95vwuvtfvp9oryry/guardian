package net.minecraft.core;

public class PositionImpl implements Position {
    protected final double x;
    protected final double y;
    protected final double z;

    public PositionImpl(double d, double e, double f) {
        this.x = d;
        this.y = e;
        this.z = f;
    }

    public double x() {
        return this.x;
    }

    public double y() {
        return this.y;
    }

    public double z() {
        return this.z;
    }
}


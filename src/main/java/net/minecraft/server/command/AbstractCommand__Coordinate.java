package net.minecraft.server.command;

public class AbstractCommand__Coordinate {
    private final double coordinate;
    private final double input;
    private final boolean relative;

    protected AbstractCommand__Coordinate(double var1, double var3, boolean var5) {
        this.coordinate = var1;
        this.input = var3;
        this.relative = var5;
    }

    public double getCoordinate() {
        return this.coordinate;
    }

    public double getInput() {
        return this.input;
    }

    public boolean isRelative() {
        return this.relative;
    }
}


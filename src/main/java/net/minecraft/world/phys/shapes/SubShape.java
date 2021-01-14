package net.minecraft.world.phys.shapes;

import net.minecraft.core.Direction;

public final class SubShape extends DiscreteVoxelShape {
    private final DiscreteVoxelShape parent;
    private final int startX;
    private final int startY;
    private final int startZ;
    private final int endX;
    private final int endY;
    private final int endZ;

    protected SubShape(DiscreteVoxelShape parent, int startX, int startY, int startZ, int endX, int endY, int endZ) {
        super(endX - startX, endY - startY, endZ - startZ);
        this.parent = parent;
        this.startX = startX;
        this.startY = startY;
        this.startZ = startZ;
        this.endX = endX;
        this.endY = endY;
        this.endZ = endZ;
    }

    @Override
    public boolean isFull(int x, int y, int z) {
        return this.parent.isFull(this.startX + x, this.startY + y, this.startZ + z);
    }

    @Override
    public void setFull(int i, int j, int k, boolean bl, boolean bl2) {
        this.parent.setFull(this.startX + i, this.startY + j, this.startZ + k, bl, bl2);
    }

    @Override
    public int firstFull(Direction.Axis axis) {
        return Math.max(0, this.parent.firstFull(axis) - axis.choose(this.startX, this.startY, this.startZ));
    }

    @Override
    public int lastFull(Direction.Axis axis) {
        return Math.min(axis.choose(this.endX, this.endY, this.endZ), this.parent.lastFull(axis) - axis.choose(this.startX, this.startY, this.startZ));
    }
}


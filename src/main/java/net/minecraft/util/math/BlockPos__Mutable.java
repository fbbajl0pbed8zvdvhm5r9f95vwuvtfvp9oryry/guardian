package net.minecraft.util.math;

public final class BlockPos__Mutable extends BlockPos {
    private int posX;
    private int posY;
    private int posZ;

    public BlockPos__Mutable() {
        this(0, 0, 0);
    }

    public BlockPos__Mutable(int var1, int var2, int var3) {
        super(0, 0, 0);
        this.posX = var1;
        this.posY = var2;
        this.posZ = var3;
    }

    @Override
    public int getX() {
        return this.posX;
    }

    @Override
    public int getY() {
        return this.posY;
    }

    @Override
    public int getZ() {
        return this.posZ;
    }

    public BlockPos__Mutable set(int var1, int var2, int var3) {
        this.posX = var1;
        this.posY = var2;
        this.posZ = var3;
        return this;
    }
}


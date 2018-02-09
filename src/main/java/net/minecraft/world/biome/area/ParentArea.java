package net.minecraft.world.biome.area;

public final class ParentArea {
    private final int x;
    private final int z;
    private final int sizeX;
    private final int sizeZ;

    public ParentArea(int i, int j, int k, int l) {
        this.x = i;
        this.z = j;
        this.sizeX = k;
        this.sizeZ = l;
    }

    public int getX() {
        return this.x;
    }

    public int getZ() {
        return this.z;
    }

    public int getSizeX() {
        return this.sizeX;
    }

    public int getSizeZ() {
        return this.sizeZ;
    }
}


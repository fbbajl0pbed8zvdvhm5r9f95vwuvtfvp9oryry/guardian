package net.minecraft.world.village;

public class VillageDoor {
    public final int x;
    public final int y;
    public final int z;
    public final int indoorsOffsetX;
    public final int indoorsOffsetZ;
    public int lastUpdateTick;
    public boolean isOutsideVillage = false;
    private int restrictedTicks = 0;

    public VillageDoor(int var1, int var2, int var3, int var4, int var5, int var6) {
        this.x = var1;
        this.y = var2;
        this.z = var3;
        this.indoorsOffsetX = var4;
        this.indoorsOffsetZ = var5;
        this.lastUpdateTick = var6;
    }

    public int squaredDistanceTo(int var1, int var2, int var3) {
        int var4 = var1 - this.x;
        int var5 = var2 - this.y;
        int var6 = var3 - this.z;
        return var4 * var4 + var5 * var5 + var6 * var6;
    }

    public int squaredDistanceToIndoors(int var1, int var2, int var3) {
        int var4 = var1 - this.x - this.indoorsOffsetX;
        int var5 = var2 - this.y;
        int var6 = var3 - this.z - this.indoorsOffsetZ;
        return var4 * var4 + var5 * var5 + var6 * var6;
    }

    public int getIndoorsX() {
        return this.x + this.indoorsOffsetX;
    }

    public int getIndoorsY() {
        return this.y;
    }

    public int getIndoorsZ() {
        return this.z + this.indoorsOffsetZ;
    }

    public boolean isIndoors(int var1, int var2) {
        int var3 = var1 - this.x;
        int var4 = var2 - this.z;
        return var3 * this.indoorsOffsetX + var4 * this.indoorsOffsetZ >= 0;
    }

    public void resetRestrictedTicks() {
        this.restrictedTicks = 0;
    }

    public void restrictOpening() {
        this.restrictedTicks++;
    }

    public int getRestrictedTicks() {
        return this.restrictedTicks;
    }
}


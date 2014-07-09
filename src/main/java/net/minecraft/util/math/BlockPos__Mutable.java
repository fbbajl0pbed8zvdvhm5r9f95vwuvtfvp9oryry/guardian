package net.minecraft.util.math;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockPos__Mutable extends BlockPos {
    public int posX;
    public int posY;
    public int posZ;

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
}


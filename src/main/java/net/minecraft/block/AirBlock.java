package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class AirBlock extends Block {
    protected AirBlock() {
        super(Material.AIR);
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canRayTrace(int var1, boolean var2) {
        return false;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
    }
}


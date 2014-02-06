package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class SoulSandBlock extends Block {
    public SoulSandBlock() {
        super(Material.SAND);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        float var3 = 0.125F;
        return new Box(var2.getX(), var2.getY(), var2.getZ(), var2.getX() + 1, var2.getY() + 1 - var3, var2.getZ() + 1);
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        var3.velocityX *= 0.4;
        var3.velocityZ *= 0.4;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}


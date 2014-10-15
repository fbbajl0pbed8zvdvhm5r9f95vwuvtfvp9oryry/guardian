package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class SoulSandBlock extends Block {
    public SoulSandBlock() {
        super(Material.SAND, MapColor.BROWN);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        float var4 = 0.125F;
        return new Box(var2.getX(), var2.getY(), var2.getZ(), var2.getX() + 1, var2.getY() + 1 - var4, var2.getZ() + 1);
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        var4.velocityX *= 0.4;
        var4.velocityZ *= 0.4;
    }
}


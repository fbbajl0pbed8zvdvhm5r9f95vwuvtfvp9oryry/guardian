package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class SoulSandBlock extends Block {
    public SoulSandBlock(int var1, int var2) {
        super(var1, var2, Material.SAND);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        float var5 = 0.125F;
        return Box.getPool().create(var2, var3, var4, var2 + 1, var3 + 1 - var5, var4 + 1);
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        var5.velocityX *= 0.4;
        var5.velocityZ *= 0.4;
    }
}


package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SlimeBlock extends TransparentBlock {
    public SlimeBlock() {
        super("slime", Material.CLAY, false);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.slipperiness = 0.8F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public void onFallenOn(World var1, BlockPos var2, Entity var3, float var4) {
        if (!var3.isSneaking()) {
            var3.takeFallDamage(var4, 0.0F);
        } else {
            super.onFallenOn(var1, var2, var3, var4);
        }
    }

    @Override
    public void beforeCollision(World var1, Entity var2) {
        if (!var2.isSneaking()) {
            if (var2.velocityY < 0.0) {
                var2.velocityY = -var2.velocityY;
            }
        } else {
            super.beforeCollision(var1, var2);
        }
    }

    @Override
    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
        if (Math.abs(var3.velocityY) < 0.1 && !var3.isSneaking()) {
            double var4 = 0.4 + Math.abs(var3.velocityY) * 0.2;
            var3.velocityX *= var4;
            var3.velocityZ *= var4;
        }

        super.onSteppedOn(var1, var2, var3);
    }
}


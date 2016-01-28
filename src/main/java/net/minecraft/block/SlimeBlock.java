package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SlimeBlock extends TransparentBlock {
    public SlimeBlock() {
        super(Material.CLAY, false, MapColor.GRASS);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.slipperiness = 0.8F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        if (entity.isSneaking()) {
            super.onFallenOn(world, blockPos, entity, f);
        } else {
            entity.takeFallDamage(f, 0.0F);
        }
    }

    @Override
    public void beforeCollision(World world, Entity entity) {
        if (entity.isSneaking()) {
            super.beforeCollision(world, entity);
        } else if (entity.velocityY < 0.0) {
            entity.velocityY = -entity.velocityY;
            if (!(entity instanceof LivingEntity)) {
                entity.velocityY *= 0.8;
            }
        }
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        if (Math.abs(entity.velocityY) < 0.1 && !entity.isSneaking()) {
            double d = 0.4 + Math.abs(entity.velocityY) * 0.2;
            entity.velocityX *= d;
            entity.velocityZ *= d;
        }

        super.onSteppedOn(world, blockPos, entity);
    }
}


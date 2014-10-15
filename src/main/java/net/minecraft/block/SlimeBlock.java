package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SlimeBlock extends TransparentBlock {
    public SlimeBlock() {
        super(Material.CLAY, false, MaterialColor.GRASS);
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.slipperiness = 0.8F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.TRANSLUCENT;
    }

    @Override
    public void onLandedUpon(World var1, BlockPos var2, Entity var3, float var4) {
        if (var3.isSneaking()) {
            super.onLandedUpon(var1, var2, var3, var4);
        } else {
            var3.handleFallDamage(var4, 0.0F);
        }
    }

    @Override
    public void setEntityVelocity(World var1, Entity var2) {
        if (var2.isSneaking()) {
            super.setEntityVelocity(var1, var2);
        } else if (var2.velocityY < 0.0) {
            var2.velocityY = -var2.velocityY;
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


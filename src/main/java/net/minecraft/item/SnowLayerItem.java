package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class SnowLayerItem extends LayeredBlockItem {
    public SnowLayerItem(Block var1, Block var2) {
        super(var1, var2);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var1.size == 0) {
            return false;
        }

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        Block var11 = var3.getBlock(var4, var5, var6);
        if (var11 == Blocks.SNOW_LAYER) {
            int var12 = var3.getBlockMetadata(var4, var5, var6);
            int var13 = var12 & 7;
            if (var13 <= 6
                && var3.isUnobstructed(this.block.getCollisionShape(var3, var4, var5, var6))
                && var3.setBlockMetadata(var4, var5, var6, var13 + 1 | var12 & -8, 2)) {
                var3.playSound(
                    var4 + 0.5F,
                    var5 + 0.5F,
                    var6 + 0.5F,
                    this.block.sounds.getPlacing(),
                    (this.block.sounds.getVolume() + 1.0F) / 2.0F,
                    this.block.sounds.getPitch() * 0.8F,
                    SoundCategory.BLOCKS
                );
                var1.size--;
                return true;
            }
        }

        return super.useOn(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10);
    }
}


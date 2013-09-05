package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class PlaceableItem extends Item {
    private Block block;

    public PlaceableItem(Block var1) {
        this.block = var1;
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        Block var11 = var3.getBlock(var4, var5, var6);
        if (var11 == Blocks.SNOW_LAYER && (var3.getBlockMetadata(var4, var5, var6) & 7) < 1) {
            var7 = 1;
        } else if (var11 != Blocks.VINE && var11 != Blocks.TALLGRASS && var11 != Blocks.DEADBUSH) {
            if (var7 == 0) {
                var5--;
            }

            if (var7 == 1) {
                var5++;
            }

            if (var7 == 2) {
                var6--;
            }

            if (var7 == 3) {
                var6++;
            }

            if (var7 == 4) {
                var4--;
            }

            if (var7 == 5) {
                var4++;
            }
        }

        if (!var2.canUseItemOn(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var1.size == 0) {
            return false;
        }

        if (var3.canPlace(this.block, var4, var5, var6, false, var7, null, var1)) {
            int var12 = this.block.getPlacementMetadata(var3, var4, var5, var6, var7, var8, var9, var10, 0);
            if (var3.setBlockWithMetadata(var4, var5, var6, this.block, var12, 3)) {
                if (var3.getBlock(var4, var5, var6) == this.block) {
                    this.block.onPlaced(var3, var4, var5, var6, var2, var1);
                    this.block.onPlaced(var3, var4, var5, var6, var12);
                }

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
            }
        }

        return true;
    }
}


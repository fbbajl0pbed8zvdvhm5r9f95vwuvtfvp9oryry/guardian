package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class LilyPadItem extends PlantBlockItem {
    public LilyPadItem(Block var1) {
        super(var1, false);
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        HitResult var4 = this.getUseTarget(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.type == HitResult__Type.BLOCK) {
            int var5 = var4.x;
            int var6 = var4.y;
            int var7 = var4.z;
            if (!var2.canModify(var3, var5, var6, var7)) {
                return var1;
            }

            if (!var3.canUseItemOn(var5, var6, var7, var4.face, var1)) {
                return var1;
            }

            if (var2.getBlock(var5, var6, var7).getMaterial() == Material.WATER
                && var2.getBlockMetadata(var5, var6, var7) == 0
                && var2.isAir(var5, var6 + 1, var7)) {
                var2.setBlock(var5, var6 + 1, var7, Blocks.LILY_PAD);
                if (!var3.abilities.creativeMode) {
                    var1.size--;
                }
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return Blocks.LILY_PAD.getColor(var1.getMetadata());
    }
}


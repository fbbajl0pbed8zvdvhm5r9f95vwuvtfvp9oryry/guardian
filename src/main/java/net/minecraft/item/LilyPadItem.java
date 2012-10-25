package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.world.World;

public class LilyPadItem extends GrassBlockItem {
    public LilyPadItem(int var1) {
        super(var1, false);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        BlockHitResult var4 = this.onHit(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.hitResult == HitResultType.TILE) {
            int var5 = var4.x;
            int var6 = var4.y;
            int var7 = var4.z;
            if (!var2.method_3637(var3, var5, var6, var7)) {
                return var1;
            }

            if (!var3.method_4570(var5, var6, var7, var4.side, var1)) {
                return var1;
            }

            if (var2.getMaterial(var5, var6, var7) == Material.WATER && var2.getBlockData(var5, var6, var7) == 0 && var2.isAir(var5, var6 + 1, var7)) {
                var2.method_3690(var5, var6 + 1, var7, Block.LILY_PAD.id);
                if (!var3.abilities.creativeMode) {
                    var1.count--;
                }
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return Block.LILY_PAD.method_459(var1.getData());
    }
}


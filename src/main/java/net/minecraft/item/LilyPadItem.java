package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class LilyPadItem extends GrassBlockItem {
    public LilyPadItem(Block var1) {
        super(var1, false);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        BlockHitResult var4 = this.onHit(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.hitResult == HitResultType.BLOCK) {
            BlockPos var5 = var4.getBlockPos();
            if (!var2.canPlayerModifyAt(var3, var5)) {
                return var1;
            }

            if (!var3.canModify(var5.offset(var4.direction), var4.direction, var1)) {
                return var1;
            }

            BlockPos var6 = var5.up();
            BlockState var7 = var2.getBlockState(var5);
            if (var7.getBlock().getMaterial() == Material.WATER && (Integer)var7.get(AbstractFluidBlock.LEVEL) == 0 && var2.isAir(var6)) {
                var2.setBlockState(var6, Blocks.LILY_PAD.getDefaultState());
                if (!var3.abilities.creativeMode) {
                    var1.count--;
                }

                var3.incrementStat(Stats.USED[Item.getRawId(this)]);
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return Blocks.LILY_PAD.getColor(Blocks.LILY_PAD.stateFromData(var1.getData()));
    }
}


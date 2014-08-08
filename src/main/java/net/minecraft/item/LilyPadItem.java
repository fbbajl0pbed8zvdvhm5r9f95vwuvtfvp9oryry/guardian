package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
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
            BlockPos var5 = var4.getPos();
            if (!var2.canModify(var3, var5)) {
                return var1;
            }

            if (!var3.canUseItemOn(var5.offset(var4.face), var4.face, var1)) {
                return var1;
            }

            BlockPos var6 = var5.up();
            BlockState var7 = var2.getBlockState(var5);
            if (var7.getBlock().getMaterial() == Material.WATER && (Integer)var7.get(LiquidBlock.LEVEL) == 0 && var2.isAir(var6)) {
                var2.setBlockState(var6, Blocks.LILY_PAD.defaultState());
                if (!var3.abilities.creativeMode) {
                    var1.size--;
                }

                var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
            }
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return Blocks.LILY_PAD.getColor(Blocks.LILY_PAD.getStateFromMetadata(var1.getMetadata()));
    }
}


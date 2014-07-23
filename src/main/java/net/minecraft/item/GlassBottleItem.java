package net.minecraft.item;

import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class GlassBottleItem extends Item {
    public GlassBottleItem() {
        this.setCreativeModeTab(CreativeModeTab.BREWING);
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

            if (var2.getBlockState(var5).getBlock().getMaterial() == Material.WATER) {
                var1.size--;
                var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
                if (var1.size <= 0) {
                    return new ItemStack(Items.POTION);
                }

                if (!var3.inventory.addItem(new ItemStack(Items.POTION))) {
                    var3.dropItem(new ItemStack(Items.POTION, 1, 0), false);
                }
            }
        }

        return var1;
    }
}


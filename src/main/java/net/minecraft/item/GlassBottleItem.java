package net.minecraft.item;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class GlassBottleItem extends Item {
    public GlassBottleItem() {
        this.setItemGroup(ItemGroup.BREWING);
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

            if (var2.getBlockState(var5).getBlock().getMaterial() == Material.WATER) {
                var1.count--;
                var3.incrementStat(Stats.USED[Item.getRawId(this)]);
                if (var1.count <= 0) {
                    return new ItemStack(Items.POTION);
                }

                if (!var3.inventory.insertStack(new ItemStack(Items.POTION))) {
                    var3.dropItem(new ItemStack(Items.POTION, 1, 0), false);
                }
            }
        }

        return var1;
    }
}


package net.minecraft.block.dispenser;

import java.util.List;
import net.minecraft.block.DispenserBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.CanPickUpItemEntityPredicate;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

final class ArmorDispenserBehavior extends ItemDispenserBehavior {
    @Override
    protected ItemStack dispenseSilently(BlockPointer var1, ItemStack var2) {
        Direction var3 = DispenserBlock.getDirection(var1.getBlockStateData());
        int var4 = var1.getBlockX() + var3.getOffsetX();
        int var5 = var1.getBlockY() + var3.getOffsetY();
        int var6 = var1.getBlockZ() + var3.getOffsetZ();
        Box var7 = Box.method_22400().method_22403(var4, var5, var6, var4 + 1, var5 + 1, var6 + 1);
        List var8 = var1.getWorld().getEntitiesInBox(LivingEntity.class, var7, new CanPickUpItemEntityPredicate(var2));
        if (var8.size() > 0) {
            LivingEntity var9 = (LivingEntity)var8.get(0);
            int var10 = var9 instanceof PlayerEntity ? 1 : 0;
            int var11 = MobEntity.getEquipableSlot(var2);
            ItemStack var12 = var2.copy();
            var12.count = 1;
            var9.setArmorSlot(var11 - var10, var12);
            if (var9 instanceof MobEntity) {
                ((MobEntity)var9).method_5388(var11, 2.0F);
            }

            var2.count--;
            return var2;
        } else {
            return super.dispenseSilently(var1, var2);
        }
    }
}


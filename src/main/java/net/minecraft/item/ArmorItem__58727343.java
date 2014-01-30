package net.minecraft.item;

import java.util.List;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.entity.ChainedEntityFilter;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityFilter__CanPickUpItemsFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.IBlockSource;

final class ArmorItem__58727343 extends DispenseItemBehavior {
    @Override
    protected ItemStack dispenseItem(IBlockSource var1, ItemStack var2) {
        BlockPos var3 = var1.getPos().offset(DispenserBlock.getDirection(var1.getBlockMetadata()));
        int var4 = var3.getX();
        int var5 = var3.getY();
        int var6 = var3.getZ();
        Box var7 = new Box(var4, var5, var6, var4 + 1, var5 + 1, var6 + 1);
        List var8 = var1.getWorld()
            .getEntitiesOfType(LivingEntity.class, var7, ChainedEntityFilter.and(EntityFilter.NOT_SPECTATOR, new EntityFilter__CanPickUpItemsFilter(var2)));
        if (var8.size() > 0) {
            LivingEntity var9 = (LivingEntity)var8.get(0);
            int var10 = var9 instanceof PlayerEntity ? 1 : 0;
            int var11 = MobEntity.getEquipmentSlot(var2);
            ItemStack var12 = var2.copy();
            var12.size = 1;
            var9.setEquipment(var11 - var10, var12);
            if (var9 instanceof MobEntity) {
                ((MobEntity)var9).setInventoryDropChances(var11, 2.0F);
            }

            var2.size--;
            return var2;
        } else {
            return super.dispenseItem(var1, var2);
        }
    }
}


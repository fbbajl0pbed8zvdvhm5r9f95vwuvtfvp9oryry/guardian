package net.minecraft.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;

public class NameTagItem extends Item {
    public NameTagItem(int var1) {
        super(var1);
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Override
    public boolean canUseOnEntity(ItemStack var1, PlayerEntity var2, LivingEntity var3) {
        if (!var1.hasCustomName()) {
            return false;
        } else if (var3 instanceof MobEntity) {
            MobEntity var4 = (MobEntity)var3;
            var4.method_5397(var1.getCustomName());
            var4.setPersistent();
            var1.count--;
            return true;
        } else {
            return super.canUseOnEntity(var1, var2, var3);
        }
    }
}


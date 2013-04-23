package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;

public class NameTagItem extends Item {
    public NameTagItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
    }

    @Override
    public boolean interact(ItemStack var1, PlayerEntity var2, LivingEntity var3) {
        if (!var1.hasCustomHoverName()) {
            return false;
        } else if (var3 instanceof MobEntity) {
            MobEntity var4 = (MobEntity)var3;
            var4.setCustomName(var1.getHoverName());
            var4.setPersistent();
            var1.size--;
            return true;
        } else {
            return super.interact(var1, var2, var3);
        }
    }
}


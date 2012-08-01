package net.minecraft.item;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.passive.animal.PigEntity;

public class SaddleItem extends Item {
    public SaddleItem(int var1) {
        super(var1);
        this.maxStackSize = 1;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    @Override
    public boolean interact(ItemStack var1, MobEntity var2) {
        if (var2 instanceof PigEntity) {
            PigEntity var3 = (PigEntity)var2;
            if (!var3.isSaddled() && !var3.isBaby()) {
                var3.setSaddled(true);
                var1.size--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean attack(ItemStack var1, MobEntity var2, MobEntity var3) {
        this.interact(var1, var2);
        return true;
    }
}


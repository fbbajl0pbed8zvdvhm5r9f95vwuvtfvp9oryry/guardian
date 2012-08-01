package net.minecraft.item;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.item.itemgroup.ItemGroup;

public class SaddleItem extends Item {
    public SaddleItem(int var1) {
        super(var1);
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.TRANSPORTATION);
    }

    @Override
    public boolean method_3353(ItemStack var1, MobEntity var2) {
        if (var2 instanceof PigEntity) {
            PigEntity var3 = (PigEntity)var2;
            if (!var3.isSaddled() && !var3.method_2662()) {
                var3.setSaddled(true);
                var1.count--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean method_3354(ItemStack var1, MobEntity var2, MobEntity var3) {
        this.method_3353(var1, var2);
        return true;
    }
}


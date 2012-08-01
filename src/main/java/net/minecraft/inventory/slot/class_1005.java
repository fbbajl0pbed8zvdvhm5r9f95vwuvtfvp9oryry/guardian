package net.minecraft.inventory.slot;

import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

class class_1005 extends Slot {
    private PlayerEntity field_4096;

    public class_1005(PlayerEntity var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.field_4096 = var1;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return method_3270(var1);
    }

    @Override
    public int getMaxStackAmount() {
        return 1;
    }

    @Override
    public void method_3298(ItemStack var1) {
        if (var1.id == Item.POTION.id && var1.getData() > 0) {
            this.field_4096.incrementStat(AchievementsAndCriterions.POTION, 1);
        }

        super.method_3298(var1);
    }

    public static boolean method_3270(ItemStack var0) {
        return var0 != null && (var0.id == Item.POTION.id || var0.id == Item.GLASS_BOTTLE.id);
    }
}


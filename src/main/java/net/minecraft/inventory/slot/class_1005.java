package net.minecraft.inventory.slot;

import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

class class_1005 extends Slot {
    private PlayerEntity field_4096;

    public class_1005(PlayerEntity var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.field_4096 = var1;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return method_6338(var1);
    }

    @Override
    public int getMaxStackAmount() {
        return 1;
    }

    @Override
    public void onTakeItem(PlayerEntity var1, ItemStack var2) {
        if (var2.getItem() == Items.POTION && var2.getData() > 0) {
            this.field_4096.incrementStat(AchievementsAndCriterions.POTION, 1);
        }

        super.onTakeItem(var1, var2);
    }

    public static boolean method_6338(ItemStack var0) {
        return var0 != null && (var0.getItem() == Items.POTION || var0.getItem() == Items.GLASS_BOTTLE);
    }
}


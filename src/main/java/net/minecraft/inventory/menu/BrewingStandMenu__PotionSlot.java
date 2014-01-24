package net.minecraft.inventory.menu;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.slot.InventorySlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.achievement.Achievements;

class BrewingStandMenu__PotionSlot extends InventorySlot {
    private PlayerEntity player;

    public BrewingStandMenu__PotionSlot(PlayerEntity var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.player = var1;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return matches(var1);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        if (var2.getItem() == Items.POTION && var2.getMetadata() > 0) {
            this.player.incrementStat(Achievements.BREW_POTION, 1);
        }

        super.onItemRemoved(var1, var2);
    }

    public static boolean matches(ItemStack var0) {
        return var0 != null && (var0.getItem() == Items.POTION || var0.getItem() == Items.GLASS_BOTTLE);
    }
}


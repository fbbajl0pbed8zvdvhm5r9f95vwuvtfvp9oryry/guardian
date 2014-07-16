package net.minecraft.inventory.slot;

import net.minecraft.block.Blocks;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item__Tier;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.stat.achievement.Achievements;

public class CraftingResultSlot extends InventorySlot {
    private final CraftingInventory craftingInventory;
    private final PlayerEntity player;
    private int removeAmount;

    public CraftingResultSlot(PlayerEntity var1, CraftingInventory var2, Inventory var3, int var4, int var5, int var6) {
        super(var3, var4, var5, var6);
        this.player = var1;
        this.craftingInventory = var2;
    }

    @Override
    public boolean isItemAllowed(ItemStack var1) {
        return false;
    }

    @Override
    public ItemStack removeItem(int var1) {
        if (this.hasItem()) {
            this.removeAmount = this.removeAmount + Math.min(var1, this.getItem().size);
        }

        return super.removeItem(var1);
    }

    @Override
    protected void onQuickMoved(ItemStack var1, int var2) {
        this.removeAmount += var2;
        this.checkAchievements(var1);
    }

    @Override
    protected void checkAchievements(ItemStack var1) {
        if (this.removeAmount > 0) {
            var1.onResult(this.player.world, this.player, this.removeAmount);
        }

        this.removeAmount = 0;
        if (var1.getItem() == Item.byBlock(Blocks.CRAFTING_TABLE)) {
            this.player.incrementStat(Achievements.CRAFT_CRAFTING_TABLE);
        }

        if (var1.getItem() instanceof PickaxeItem) {
            this.player.incrementStat(Achievements.CRAFT_PICKAXE);
        }

        if (var1.getItem() == Item.byBlock(Blocks.FURNACE)) {
            this.player.incrementStat(Achievements.CRAFT_FURNACE);
        }

        if (var1.getItem() instanceof HoeItem) {
            this.player.incrementStat(Achievements.CRAFT_WOODEN_HOE);
        }

        if (var1.getItem() == Items.BREAD) {
            this.player.incrementStat(Achievements.CRAFT_BREAD);
        }

        if (var1.getItem() == Items.CAKE) {
            this.player.incrementStat(Achievements.CRAFT_CAKE);
        }

        if (var1.getItem() instanceof PickaxeItem && ((PickaxeItem)var1.getItem()).getTier() != Item__Tier.WOOD) {
            this.player.incrementStat(Achievements.CRAFT_BETTER_PICKAXE);
        }

        if (var1.getItem() instanceof SwordItem) {
            this.player.incrementStat(Achievements.CRAFT_SWORD);
        }

        if (var1.getItem() == Item.byBlock(Blocks.ENCHANTING_TABLE)) {
            this.player.incrementStat(Achievements.CRAFT_ENCHANTING_TABLE);
        }

        if (var1.getItem() == Item.byBlock(Blocks.BOOKSHELF)) {
            this.player.incrementStat(Achievements.CRAFT_BOOKSHELF);
        }

        if (var1.getItem() == Items.GOLDEN_APPLE && var1.getMetadata() == 1) {
            this.player.incrementStat(Achievements.EAT_ENCHANTED_GOLDEN_APPLE);
        }
    }

    @Override
    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        this.checkAchievements(var2);
        ItemStack[] var3 = CraftingManager.getInstance().getRemainder(this.craftingInventory, var1.world);

        for (int var4 = 0; var4 < var3.length; var4++) {
            ItemStack var5 = this.craftingInventory.getItem(var4);
            ItemStack var6 = var3[var4];
            if (var5 != null) {
                this.craftingInventory.removeItem(var4, 1);
            }

            if (var6 != null) {
                if (this.craftingInventory.getItem(var4) == null) {
                    this.craftingInventory.setItem(var4, var6);
                } else if (!this.player.inventory.addItem(var6)) {
                    this.player.dropItem(var6, false);
                }
            }
        }
    }
}


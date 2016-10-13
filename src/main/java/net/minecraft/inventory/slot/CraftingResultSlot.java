package net.minecraft.inventory.slot;

import net.minecraft.block.Blocks;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.DefaultedList;

public class CraftingResultSlot extends InventorySlot {
    private final CraftingInventory craftingInventory;
    private final PlayerEntity player;
    private int removeAmount;

    public CraftingResultSlot(PlayerEntity playerEntity, CraftingInventory craftingInventory, Inventory inventory, int i, int j, int k) {
        super(inventory, i, j, k);
        this.player = playerEntity;
        this.craftingInventory = craftingInventory;
    }

    @Override
    public boolean isItemAllowed(ItemStack itemStack) {
        return false;
    }

    @Override
    public ItemStack removeItem(int i) {
        if (this.hasItem()) {
            this.removeAmount = this.removeAmount + Math.min(i, this.getItem().getSize());
        }

        return super.removeItem(i);
    }

    @Override
    protected void onQuickMoved(ItemStack itemStack, int i) {
        this.removeAmount += i;
        this.checkAchievements(itemStack);
    }

    @Override
    protected void onSwapCraft(int i) {
        this.removeAmount += i;
    }

    @Override
    protected void checkAchievements(ItemStack itemStack) {
        if (this.removeAmount > 0) {
            itemStack.onResult(this.player.world, this.player, this.removeAmount);
        }

        this.removeAmount = 0;
        if (itemStack.getItem() == Item.byBlock(Blocks.CRAFTING_TABLE)) {
            this.player.incrementStat(Achievements.CRAFT_CRAFTING_TABLE);
        }

        if (itemStack.getItem() instanceof PickaxeItem) {
            this.player.incrementStat(Achievements.CRAFT_PICKAXE);
        }

        if (itemStack.getItem() == Item.byBlock(Blocks.FURNACE)) {
            this.player.incrementStat(Achievements.CRAFT_FURNACE);
        }

        if (itemStack.getItem() instanceof HoeItem) {
            this.player.incrementStat(Achievements.CRAFT_WOODEN_HOE);
        }

        if (itemStack.getItem() == Items.BREAD) {
            this.player.incrementStat(Achievements.CRAFT_BREAD);
        }

        if (itemStack.getItem() == Items.CAKE) {
            this.player.incrementStat(Achievements.CRAFT_CAKE);
        }

        if (itemStack.getItem() instanceof PickaxeItem && ((PickaxeItem)itemStack.getItem()).getTier() != Item.Tier.WOOD) {
            this.player.incrementStat(Achievements.CRAFT_BETTER_PICKAXE);
        }

        if (itemStack.getItem() instanceof SwordItem) {
            this.player.incrementStat(Achievements.CRAFT_SWORD);
        }

        if (itemStack.getItem() == Item.byBlock(Blocks.ENCHANTING_TABLE)) {
            this.player.incrementStat(Achievements.CRAFT_ENCHANTING_TABLE);
        }

        if (itemStack.getItem() == Item.byBlock(Blocks.BOOKSHELF)) {
            this.player.incrementStat(Achievements.CRAFT_BOOKSHELF);
        }
    }

    @Override
    public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
        this.checkAchievements(itemStack);
        DefaultedList<ItemStack> defaultedList = CraftingManager.getInstance().getRemainder(this.craftingInventory, playerEntity.world);

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack2 = this.craftingInventory.getItem(i);
            ItemStack itemStack3 = defaultedList.get(i);
            if (!itemStack2.isEmpty()) {
                this.craftingInventory.removeItem(i, 1);
                itemStack2 = this.craftingInventory.getItem(i);
            }

            if (!itemStack3.isEmpty()) {
                if (itemStack2.isEmpty()) {
                    this.craftingInventory.setItem(i, itemStack3);
                } else if (ItemStack.matchesItem(itemStack2, itemStack3) && ItemStack.matchesNbt(itemStack2, itemStack3)) {
                    itemStack3.increase(itemStack2.getSize());
                    this.craftingInventory.setItem(i, itemStack3);
                } else if (!this.player.inventory.addItem(itemStack3)) {
                    this.player.dropItem(itemStack3, false);
                }
            }
        }

        return itemStack;
    }
}


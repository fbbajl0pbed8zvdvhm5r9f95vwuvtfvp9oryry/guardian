package net.minecraft.inventory.slot;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stat.achievement.Achievements;

public class CraftingResultSlot extends InventorySlot {
    private final Inventory craftingInventory;
    private PlayerEntity player;
    private int removeAmount;

    public CraftingResultSlot(PlayerEntity var1, Inventory var2, Inventory var3, int var4, int var5, int var6) {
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
        var1.onResult(this.player.world, this.player, this.removeAmount);
        this.removeAmount = 0;
        if (var1.id == Block.CRAFTING_TABLE.id) {
            this.player.incrementStat(Achievements.CRAFT_CRAFTING_TABLE, 1);
        } else if (var1.id == Item.WOODEN_PICKAXE.id) {
            this.player.incrementStat(Achievements.CRAFT_PICKAXE, 1);
        } else if (var1.id == Block.FURNACE.id) {
            this.player.incrementStat(Achievements.CRAFT_FURNACE, 1);
        } else if (var1.id == Item.WOODEN_HOE.id) {
            this.player.incrementStat(Achievements.CRAFT_WOODEN_HOE, 1);
        } else if (var1.id == Item.BREAD.id) {
            this.player.incrementStat(Achievements.CRAFT_BREAD, 1);
        } else if (var1.id == Item.CAKE.id) {
            this.player.incrementStat(Achievements.CRAFT_CAKE, 1);
        } else if (var1.id == Item.STONE_PICKAXE.id) {
            this.player.incrementStat(Achievements.CRAFT_BETTER_PICKAXE, 1);
        } else if (var1.id == Item.WOODEN_SWORD.id) {
            this.player.incrementStat(Achievements.CRAFT_SWORD, 1);
        } else if (var1.id == Block.ENCHANTING_TABLE.id) {
            this.player.incrementStat(Achievements.CRAFT_ENCHANTING_TABLE, 1);
        } else if (var1.id == Block.BOOKSHELF.id) {
            this.player.incrementStat(Achievements.CRAFT_BOOKSHELF, 1);
        }
    }

    @Override
    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        this.checkAchievements(var2);

        for (int var3 = 0; var3 < this.craftingInventory.getSize(); var3++) {
            ItemStack var4 = this.craftingInventory.getItem(var3);
            if (var4 != null) {
                this.craftingInventory.removeItem(var3, 1);
                if (var4.getItem().hasRecipeRemainder()) {
                    ItemStack var5 = new ItemStack(var4.getItem().getRecipeRemainder());
                    if (!var4.getItem().insertable(var4) || !this.player.inventory.addItem(var5)) {
                        if (this.craftingInventory.getItem(var3) == null) {
                            this.craftingInventory.setItem(var3, var5);
                        } else {
                            this.player.dropItem(var5);
                        }
                    }
                }
            }
        }
    }
}


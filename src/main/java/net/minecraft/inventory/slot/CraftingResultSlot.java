package net.minecraft.inventory.slot;

import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class CraftingResultSlot extends Slot {
    private final Inventory field_4147;
    private PlayerEntity player;
    private int amount;

    public CraftingResultSlot(PlayerEntity var1, Inventory var2, Inventory var3, int var4, int var5, int var6) {
        super(var3, var4, var5, var6);
        this.player = var1;
        this.field_4147 = var2;
    }

    @Override
    public boolean canInsert(ItemStack var1) {
        return false;
    }

    @Override
    public ItemStack takeStack(int var1) {
        if (this.hasStack()) {
            this.amount = this.amount + Math.min(var1, this.getStack().count);
        }

        return super.takeStack(var1);
    }

    @Override
    protected void onCrafted(ItemStack var1, int var2) {
        this.amount += var2;
        this.onCrafted(var1);
    }

    @Override
    protected void onCrafted(ItemStack var1) {
        var1.onCraft(this.player.world, this.player, this.amount);
        this.amount = 0;
        if (var1.id == Block.CRAFTING_TABLE.id) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_WORK_BENCH, 1);
        } else if (var1.id == Item.WOOD_PICKAXE.id) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_PICKAXE, 1);
        } else if (var1.id == Block.FURNACE.id) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_FURNACE, 1);
        } else if (var1.id == Item.WOOD_HOE.id) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_HOE, 1);
        } else if (var1.id == Item.BREAD.id) {
            this.player.incrementStat(AchievementsAndCriterions.MAKE_BREAD, 1);
        } else if (var1.id == Item.CAKE.id) {
            this.player.incrementStat(AchievementsAndCriterions.BAKE_CAKE, 1);
        } else if (var1.id == Item.STONE_PICKAXE.id) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_BETTER_PICKAXE, 1);
        } else if (var1.id == Item.WOOD_SWORD.id) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_SWORD, 1);
        } else if (var1.id == Block.ENCHANTING_TABLE.id) {
            this.player.incrementStat(AchievementsAndCriterions.ENCHANTMENTS, 1);
        } else if (var1.id == Block.BOOKSHELF.id) {
            this.player.incrementStat(AchievementsAndCriterions.BOOKCASE, 1);
        }
    }

    @Override
    public void method_3298(ItemStack var1) {
        this.onCrafted(var1);

        for (int var2 = 0; var2 < this.field_4147.getInvSize(); var2++) {
            ItemStack var3 = this.field_4147.getInvStack(var2);
            if (var3 != null) {
                this.field_4147.takeInvStack(var2, 1);
                if (var3.getItem().isFood()) {
                    ItemStack var4 = new ItemStack(var3.getItem().getRecipeRemainder());
                    if (!var3.getItem().method_3380(var3) || !this.player.inventory.insertStack(var4)) {
                        if (this.field_4147.getInvStack(var2) == null) {
                            this.field_4147.setInvStack(var2, var4);
                        } else {
                            this.player.dropStack(var4);
                        }
                    }
                }
            }
        }
    }
}


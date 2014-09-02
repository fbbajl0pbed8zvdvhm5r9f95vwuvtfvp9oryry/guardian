package net.minecraft.inventory.slot;

import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.RecipeDispatcher;

public class CraftingResultSlot extends Slot {
    private final CraftingInventory craftingInv;
    private final PlayerEntity player;
    private int amount;

    public CraftingResultSlot(PlayerEntity var1, CraftingInventory var2, Inventory var3, int var4, int var5, int var6) {
        super(var3, var4, var5, var6);
        this.player = var1;
        this.craftingInv = var2;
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
        if (this.amount > 0) {
            var1.onCraft(this.player.world, this.player, this.amount);
        }

        this.amount = 0;
        if (var1.getItem() == Item.fromBlock(Blocks.CRAFTING_TABLE)) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_WORK_BENCH);
        }

        if (var1.getItem() instanceof PickaxeItem) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_PICKAXE);
        }

        if (var1.getItem() == Item.fromBlock(Blocks.FURNACE)) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_FURNACE);
        }

        if (var1.getItem() instanceof HoeItem) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_HOE);
        }

        if (var1.getItem() == Items.BREAD) {
            this.player.incrementStat(AchievementsAndCriterions.MAKE_BREAD);
        }

        if (var1.getItem() == Items.CAKE) {
            this.player.incrementStat(AchievementsAndCriterions.BAKE_CAKE);
        }

        if (var1.getItem() instanceof PickaxeItem && ((PickaxeItem)var1.getItem()).method_6345() != ToolMaterial.WOOD) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_BETTER_PICKAXE);
        }

        if (var1.getItem() instanceof SwordItem) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_SWORD);
        }

        if (var1.getItem() == Item.fromBlock(Blocks.ENCHANTING_TABLE)) {
            this.player.incrementStat(AchievementsAndCriterions.ENCHANTMENTS);
        }

        if (var1.getItem() == Item.fromBlock(Blocks.BOOKSHELF)) {
            this.player.incrementStat(AchievementsAndCriterions.BOOKCASE);
        }

        if (var1.getItem() == Items.GOLDEN_APPLE && var1.getData() == 1) {
            this.player.incrementStat(AchievementsAndCriterions.OVERPOWERED);
        }
    }

    @Override
    public void onTakeItem(PlayerEntity var1, ItemStack var2) {
        this.onCrafted(var2);
        ItemStack[] var3 = RecipeDispatcher.getInstance().getRemainders(this.craftingInv, var1.world);

        for (int var4 = 0; var4 < var3.length; var4++) {
            ItemStack var5 = this.craftingInv.getInvStack(var4);
            ItemStack var6 = var3[var4];
            if (var5 != null) {
                this.craftingInv.takeInvStack(var4, 1);
            }

            if (var6 != null) {
                if (this.craftingInv.getInvStack(var4) == null) {
                    this.craftingInv.setInvStack(var4, var6);
                } else if (!this.player.inventory.insertStack(var6)) {
                    this.player.dropItem(var6, false);
                }
            }
        }
    }
}


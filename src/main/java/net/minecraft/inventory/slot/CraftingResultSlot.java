package net.minecraft.inventory.slot;

import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;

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
        if (var1.getItem() == Item.fromBlock(Blocks.CRAFTING_TABLE)) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_WORK_BENCH, 1);
        }

        if (var1.getItem() instanceof PickaxeItem) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_PICKAXE, 1);
        }

        if (var1.getItem() == Item.fromBlock(Blocks.FURNACE)) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_FURNACE, 1);
        }

        if (var1.getItem() instanceof HoeItem) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_HOE, 1);
        }

        if (var1.getItem() == Items.BREAD) {
            this.player.incrementStat(AchievementsAndCriterions.MAKE_BREAD, 1);
        }

        if (var1.getItem() == Items.CAKE) {
            this.player.incrementStat(AchievementsAndCriterions.BAKE_CAKE, 1);
        }

        if (var1.getItem() instanceof PickaxeItem && ((PickaxeItem)var1.getItem()).method_6345() != ToolMaterial.WOOD) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_BETTER_PICKAXE, 1);
        }

        if (var1.getItem() instanceof SwordItem) {
            this.player.incrementStat(AchievementsAndCriterions.BUILD_SWORD, 1);
        }

        if (var1.getItem() == Item.fromBlock(Blocks.ENCHANTING_TABLE)) {
            this.player.incrementStat(AchievementsAndCriterions.ENCHANTMENTS, 1);
        }

        if (var1.getItem() == Item.fromBlock(Blocks.BOOKSHELF)) {
            this.player.incrementStat(AchievementsAndCriterions.BOOKCASE, 1);
        }
    }

    @Override
    public void onTakeItem(PlayerEntity var1, ItemStack var2) {
        this.onCrafted(var2);

        for (int var3 = 0; var3 < this.field_4147.getInvSize(); var3++) {
            ItemStack var4 = this.field_4147.getInvStack(var3);
            if (var4 != null) {
                this.field_4147.takeInvStack(var3, 1);
                if (var4.getItem().isFood()) {
                    ItemStack var5 = new ItemStack(var4.getItem().getRecipeRemainder());
                    if (!var4.getItem().method_3380(var4) || !this.player.inventory.insertStack(var5)) {
                        if (this.field_4147.getInvStack(var3) == null) {
                            this.field_4147.setInvStack(var3, var5);
                        } else {
                            this.player.dropItem(var5, false);
                        }
                    }
                }
            }
        }
    }
}


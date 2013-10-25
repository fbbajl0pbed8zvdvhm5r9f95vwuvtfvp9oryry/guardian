package net.minecraft.inventory.slot;

import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.SmeltingRecipeRegistry;
import net.minecraft.util.math.MathHelper;

public class FurnaceOutputSlot extends Slot {
    private PlayerEntity player;
    private int amount;

    public FurnaceOutputSlot(PlayerEntity var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.player = var1;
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
    public void onTakeItem(PlayerEntity var1, ItemStack var2) {
        this.onCrafted(var2);
        super.onTakeItem(var1, var2);
    }

    @Override
    protected void onCrafted(ItemStack var1, int var2) {
        this.amount += var2;
        this.onCrafted(var1);
    }

    @Override
    protected void onCrafted(ItemStack var1) {
        var1.onCraft(this.player.world, this.player, this.amount);
        if (!this.player.world.isClient) {
            int var2 = this.amount;
            float var3 = SmeltingRecipeRegistry.getInstance().getXp(var1);
            if (var3 == 0.0F) {
                var2 = 0;
            } else if (var3 < 1.0F) {
                int var4 = MathHelper.floor(var2 * var3);
                if (var4 < MathHelper.ceil(var2 * var3) && (float)Math.random() < var2 * var3 - var4) {
                    var4++;
                }

                var2 = var4;
            }

            while (var2 > 0) {
                int var5 = ExperienceOrbEntity.roundToOrbSize(var2);
                var2 -= var5;
                this.player.world.spawnEntity(new ExperienceOrbEntity(this.player.world, this.player.x, this.player.y + 0.5, this.player.z + 0.5, var5));
            }
        }

        this.amount = 0;
        if (var1.getItem() == Items.IRON_INGOT) {
            this.player.incrementStat(AchievementsAndCriterions.ACQUIRE_IRON, 1);
        }

        if (var1.getItem() == Items.COOKED_FISH) {
            this.player.incrementStat(AchievementsAndCriterions.COOK_FISH, 1);
        }
    }
}


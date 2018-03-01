package net.minecraft.inventory.slot;

import java.util.Map.Entry;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.crafting.recipe.RecipeUnlocker;
import net.minecraft.crafting.recipe.SmeltingRecipe;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

public class FurnaceResultSlot extends InventorySlot {
    private final PlayerEntity player;
    private int removeAmount;

    public FurnaceResultSlot(PlayerEntity playerEntity, Inventory inventory, int i, int j, int k) {
        super(inventory, i, j, k);
        this.player = playerEntity;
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
    public ItemStack onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
        this.checkAchievements(itemStack);
        super.onItemRemoved(playerEntity, itemStack);
        return itemStack;
    }

    @Override
    protected void onQuickMoved(ItemStack itemStack, int i) {
        this.removeAmount += i;
        this.checkAchievements(itemStack);
    }

    @Override
    protected void checkAchievements(ItemStack itemStack) {
        itemStack.onResult(this.player.world, this.player, this.removeAmount);
        if (!this.player.world.isClient) {
            for (Entry<Identifier, Integer> entry : ((FurnaceBlockEntity)this.inventory).getUsedRecipes().entrySet()) {
                SmeltingRecipe smeltingRecipe = (SmeltingRecipe)this.player.world.getCraftingManager().getRecipe(entry.getKey());
                float f;
                if (smeltingRecipe != null) {
                    f = smeltingRecipe.getXp();
                } else {
                    f = 0.0F;
                }

                int i = entry.getValue();
                if (f == 0.0F) {
                    i = 0;
                } else if (f < 1.0F) {
                    int j = MathHelper.floor(i * f);
                    if (j < MathHelper.ceil(i * f) && Math.random() < i * f - j) {
                        j++;
                    }

                    i = j;
                }

                while (i > 0) {
                    int k = ExperienceOrbEntity.roundSize(i);
                    i -= k;
                    this.player.world.addEntity(new ExperienceOrbEntity(this.player.world, this.player.x, this.player.y + 0.5, this.player.z + 0.5, k));
                }
            }

            ((RecipeUnlocker)this.inventory).unlockLastRecipe(this.player);
        }

        this.removeAmount = 0;
    }
}


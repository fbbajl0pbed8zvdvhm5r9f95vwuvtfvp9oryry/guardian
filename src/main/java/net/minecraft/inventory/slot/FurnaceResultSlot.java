package net.minecraft.inventory.slot;

import javax.annotation.Nullable;
import net.minecraft.crafting.SmeltingManager;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.MathHelper;

public class FurnaceResultSlot extends InventorySlot {
    private final PlayerEntity player;
    private int removeAmount;

    public FurnaceResultSlot(PlayerEntity playerEntity, Inventory inventory, int i, int j, int k) {
        super(inventory, i, j, k);
        this.player = playerEntity;
    }

    @Override
    public boolean isItemAllowed(@Nullable ItemStack itemStack) {
        return false;
    }

    @Override
    public ItemStack removeItem(int i) {
        if (this.hasItem()) {
            this.removeAmount = this.removeAmount + Math.min(i, this.getItem().size);
        }

        return super.removeItem(i);
    }

    @Override
    public void onItemRemoved(PlayerEntity playerEntity, ItemStack itemStack) {
        this.checkAchievements(itemStack);
        super.onItemRemoved(playerEntity, itemStack);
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
            int i = this.removeAmount;
            float f = SmeltingManager.getInstance().getXp(itemStack);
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

        this.removeAmount = 0;
        if (itemStack.getItem() == Items.IRON_INGOT) {
            this.player.incrementStat(Achievements.GET_IRON_INGOT);
        }

        if (itemStack.getItem() == Items.COOKED_FISH) {
            this.player.incrementStat(Achievements.COOK_FISH);
        }
    }
}


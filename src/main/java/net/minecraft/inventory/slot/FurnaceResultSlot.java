package net.minecraft.inventory.slot;

import net.minecraft.crafting.SmeltingManager;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.math.MathHelper;

public class FurnaceResultSlot extends InventorySlot {
    private PlayerEntity player;
    private int removeAmount;

    public FurnaceResultSlot(PlayerEntity var1, Inventory var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.player = var1;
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
    public void onItemRemoved(PlayerEntity var1, ItemStack var2) {
        this.checkAchievements(var2);
        super.onItemRemoved(var1, var2);
    }

    @Override
    protected void onQuickMoved(ItemStack var1, int var2) {
        this.removeAmount += var2;
        this.checkAchievements(var1);
    }

    @Override
    protected void checkAchievements(ItemStack var1) {
        var1.onResult(this.player.world, this.player, this.removeAmount);
        if (!this.player.world.isMultiplayer) {
            int var2 = this.removeAmount;
            float var3 = SmeltingManager.getInstance().getXp(var1);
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
                int var5 = ExperienceOrbEntity.roundSize(var2);
                var2 -= var5;
                this.player.world.addEntity(new ExperienceOrbEntity(this.player.world, this.player.x, this.player.y + 0.5, this.player.z + 0.5, var5));
            }
        }

        this.removeAmount = 0;
        if (var1.getItem() == Items.IRON_INGOT) {
            this.player.incrementStat(Achievements.GET_IRON_INGOT, 1);
        }

        if (var1.getItem() == Items.COOKED_FISH) {
            this.player.incrementStat(Achievements.COOK_FISH, 1);
        }
    }
}


package net.minecraft.inventory.slot;

import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;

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
        if (!this.player.world.isClient && this.inventory instanceof FurnaceBlockEntity) {
            ((FurnaceBlockEntity)this.inventory).m_39632670(this.player);
        }

        this.removeAmount = 0;
    }
}


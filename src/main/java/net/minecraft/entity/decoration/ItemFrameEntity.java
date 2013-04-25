package net.minecraft.entity.decoration;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ItemFrameEntity extends DecorationEntity {
    private float setDropChance = 1.0F;

    public ItemFrameEntity(World var1) {
        super(var1);
    }

    public ItemFrameEntity(World var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4, var5);
        this.setDirection(var5);
    }

    @Override
    protected void registerSyncedData() {
        this.getSyncedData().add(2, 5);
        this.getSyncedData().register(3, (byte)0);
    }

    @Override
    public int getWidth() {
        return 9;
    }

    @Override
    public int getHeight() {
        return 9;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRender(double var1) {
        double var3 = 16.0;
        var3 *= 64.0 * this.viewDistanceScaling;
        return var1 < var3 * var3;
    }

    @Override
    public void onAttack() {
        this.dropItem(new ItemStack(Item.ITEM_FRAME), 0.0F);
        ItemStack var1 = this.getDisplayItem();
        if (var1 != null && this.random.nextFloat() < this.setDropChance) {
            var1 = var1.copy();
            var1.setItemFrame(null);
            this.dropItem(var1, 0.0F);
        }
    }

    public ItemStack getDisplayItem() {
        return this.getSyncedData().getItem(2);
    }

    public void setDisplayItem(ItemStack var1) {
        var1 = var1.copy();
        var1.size = 1;
        var1.setItemFrame(this);
        this.getSyncedData().update(2, var1);
        this.getSyncedData().markDirty(2);
    }

    public int rotation() {
        return this.getSyncedData().getByte(3);
    }

    public void setItemRotation(int var1) {
        this.getSyncedData().update(3, (byte)(var1 % 4));
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        if (this.getDisplayItem() != null) {
            var1.putCompound("Item", this.getDisplayItem().writeNbt(new NbtCompound()));
            var1.putByte("ItemRotation", (byte)this.rotation());
            var1.putFloat("ItemDropChance", this.setDropChance);
        }

        super.writeCustomNbt(var1);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        NbtCompound var2 = var1.getCompound("Item");
        if (var2 != null && !var2.isEmpty()) {
            this.setDisplayItem(ItemStack.fromNbt(var2));
            this.setItemRotation(var1.getByte("ItemRotation"));
            if (var1.contains("ItemDropChance")) {
                this.setDropChance = var1.getFloat("ItemDropChance");
            }
        }

        super.readCustomNbt(var1);
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        if (this.getDisplayItem() == null) {
            ItemStack var2 = var1.getDisplayItemInHand();
            if (var2 != null && !this.world.isMultiplayer) {
                this.setDisplayItem(var2);
                if (!var1.abilities.creativeMode && --var2.size <= 0) {
                    var1.inventory.setItem(var1.inventory.selectedSlot, null);
                }
            }
        } else if (!this.world.isMultiplayer) {
            this.setItemRotation(this.rotation() + 1);
        }

        return true;
    }
}


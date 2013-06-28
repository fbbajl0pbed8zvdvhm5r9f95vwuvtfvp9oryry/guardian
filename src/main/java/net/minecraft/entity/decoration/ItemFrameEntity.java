package net.minecraft.entity.decoration;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.map.MapState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ItemFrameEntity extends AbstractDecorationEntity {
    private float setDropChance = 1.0F;

    public ItemFrameEntity(World var1) {
        super(var1);
    }

    public ItemFrameEntity(World var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4, var5);
        this.method_4460(var5);
    }

    @Override
    protected void initDataTracker() {
        this.getDataTracker().addEntry(2, 5);
        this.getDataTracker().track(3, (byte)0);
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
        var3 *= 64.0 * this.renderDistanceMultiplier;
        return var1 < var3 * var3;
    }

    @Override
    public void onBreak(Entity var1) {
        ItemStack var2 = this.getHeldItemStack();
        if (var1 instanceof PlayerEntity) {
            PlayerEntity var3 = (PlayerEntity)var1;
            if (var3.abilities.creativeMode) {
                this.removeFromFrame(var2);
                return;
            }
        }

        this.dropItem(new ItemStack(Item.ITEM_FRAME), 0.0F);
        if (var2 != null && this.random.nextFloat() < this.setDropChance) {
            var2 = var2.copy();
            this.removeFromFrame(var2);
            this.dropItem(var2, 0.0F);
        }
    }

    private void removeFromFrame(ItemStack var1) {
        if (var1 != null) {
            if (var1.id == Item.MAP.id) {
                MapState var2 = ((FilledMapItem)var1.getItem()).getMapState(var1, this.world);
                var2.icons.remove("frame-" + this.id);
            }

            var1.setInItemFrame(null);
        }
    }

    public ItemStack getHeldItemStack() {
        return this.getDataTracker().getStack(2);
    }

    public void setHeldItemStack(ItemStack var1) {
        var1 = var1.copy();
        var1.count = 1;
        var1.setInItemFrame(this);
        this.getDataTracker().setProperty(2, var1);
        this.getDataTracker().markDirty(2);
    }

    public int rotation() {
        return this.getDataTracker().getByte(3);
    }

    public void setRotation(int var1) {
        this.getDataTracker().setProperty(3, (byte)(var1 % 4));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        if (this.getHeldItemStack() != null) {
            var1.put("Item", this.getHeldItemStack().toNbt(new NbtCompound()));
            var1.putByte("ItemRotation", (byte)this.rotation());
            var1.putFloat("ItemDropChance", this.setDropChance);
        }

        super.writeCustomDataToNbt(var1);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        NbtCompound var2 = var1.getCompound("Item");
        if (var2 != null && !var2.isEmpty()) {
            this.setHeldItemStack(ItemStack.fromNbt(var2));
            this.setRotation(var1.getByte("ItemRotation"));
            if (var1.contains("ItemDropChance")) {
                this.setDropChance = var1.getFloat("ItemDropChance");
            }
        }

        super.readCustomDataFromNbt(var1);
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        if (this.getHeldItemStack() == null) {
            ItemStack var2 = var1.getStackInHand();
            if (var2 != null && !this.world.isClient) {
                this.setHeldItemStack(var2);
                if (!var1.abilities.creativeMode && --var2.count <= 0) {
                    var1.inventory.setInvStack(var1.inventory.selectedSlot, null);
                }
            }
        } else if (!this.world.isClient) {
            this.setRotation(this.rotation() + 1);
        }

        return true;
    }
}


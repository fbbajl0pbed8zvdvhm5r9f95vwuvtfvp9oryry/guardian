package net.minecraft.entity.vehicle;

import net.minecraft.block.entity.LockableScreenHandlerFactory;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.ScreenHandlerLock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.ItemScatterer;
import net.minecraft.world.World;

public abstract class StorageMinecartEntity extends AbstractMinecartEntity implements LockableScreenHandlerFactory {
    private ItemStack[] stacks = new ItemStack[36];
    private boolean field_6145 = true;

    public StorageMinecartEntity(World var1) {
        super(var1);
    }

    public StorageMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            ItemScatterer.spawn(this.world, this, this);
        }
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.stacks[var1];
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.stacks[var1] != null) {
            if (this.stacks[var1].count <= var2) {
                ItemStack var4 = this.stacks[var1];
                this.stacks[var1] = null;
                return var4;
            }

            ItemStack var3 = this.stacks[var1].split(var2);
            if (this.stacks[var1].count == 0) {
                this.stacks[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.stacks[var1] != null) {
            ItemStack var2 = this.stacks[var1];
            this.stacks[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.stacks[var1] = var2;
        if (var2 != null && var2.count > this.getInvMaxStackAmount()) {
            var2.count = this.getInvMaxStackAmount();
        }
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.removed ? false : !(var1.squaredDistanceTo(this) > 64.0);
    }

    @Override
    public void onInvOpen(PlayerEntity var1) {
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public String getTranslationKey() {
        return this.hasCustomName() ? this.getCustomName() : "container.minecart";
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public void teleportToDimension(int var1) {
        this.field_6145 = false;
        super.teleportToDimension(var1);
    }

    @Override
    public void remove() {
        if (this.field_6145) {
            ItemScatterer.spawn(this.world, this, this);
        }

        super.remove();
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.stacks.length; var3++) {
            if (this.stacks[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.stacks[var3].toNbt(var4);
                var2.add(var4);
            }
        }

        var1.put("Items", var2);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.stacks = new ItemStack[this.getInvSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            int var5 = var4.getByte("Slot") & 255;
            if (var5 >= 0 && var5 < this.stacks.length) {
                this.stacks[var5] = ItemStack.fromNbt(var4);
            }
        }
    }

    @Override
    public boolean openInventory(PlayerEntity var1) {
        if (!this.world.isClient) {
            var1.openInventory(this);
        }

        return true;
    }

    @Override
    protected void applySlowdown() {
        int var1 = 15 - ScreenHandler.calculateComparatorOutput(this);
        float var2 = 0.98F + var1 * 0.001F;
        this.velocityX *= var2;
        this.velocityY *= 0.0;
        this.velocityZ *= var2;
    }

    @Override
    public int getProperty(int var1) {
        return 0;
    }

    @Override
    public void setProperty(int var1, int var2) {
    }

    @Override
    public int getProperties() {
        return 0;
    }

    @Override
    public boolean hasLock() {
        return false;
    }

    @Override
    public void setLock(ScreenHandlerLock var1) {
    }

    @Override
    public ScreenHandlerLock getLock() {
        return ScreenHandlerLock.NONE;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.stacks.length; var1++) {
            this.stacks[var1] = null;
        }
    }
}


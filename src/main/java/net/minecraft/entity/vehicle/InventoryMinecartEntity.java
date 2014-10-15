package net.minecraft.entity.vehicle;

import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;

public abstract class InventoryMinecartEntity extends MinecartEntity implements LockableMenuProvider {
    private ItemStack[] items = new ItemStack[36];
    private boolean dropContents = true;

    public InventoryMinecartEntity(World var1) {
        super(var1);
    }

    public InventoryMinecartEntity(World var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public void dropItems(DamageSource var1) {
        super.dropItems(var1);
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            InventoryUtils.dropItems(this.world, this, this);
        }
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.items[var1];
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.items[var1] != null) {
            if (this.items[var1].size <= var2) {
                ItemStack var4 = this.items[var1];
                this.items[var1] = null;
                return var4;
            }

            ItemStack var3 = this.items[var1].split(var2);
            if (this.items[var1].size == 0) {
                this.items[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.items[var1] != null) {
            ItemStack var2 = this.items[var1];
            this.items[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.items[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
        }
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.removed ? false : !(var1.squaredDistanceTo(this) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.getCustomName() : "container.minecart";
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void changeDimension(int var1) {
        this.dropContents = false;
        super.changeDimension(var1);
    }

    @Override
    public void remove() {
        if (this.dropContents) {
            InventoryUtils.dropItems(this.world, this, this);
        }

        super.remove();
    }

    @Override
    protected void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.items.length; var3++) {
            if (this.items[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.items[var3].writeNbt(var4);
                var2.addElement(var4);
            }
        }

        var1.put("Items", var2);
    }

    @Override
    protected void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.items = new ItemStack[this.getSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            int var5 = var4.getByte("Slot") & 255;
            if (var5 >= 0 && var5 < this.items.length) {
                this.items[var5] = ItemStack.fromNbt(var4);
            }
        }
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        if (!this.world.isClient) {
            var1.openChestMenu(this);
        }

        return true;
    }

    @Override
    protected void applySlowdown() {
        int var1 = 15 - InventoryMenu.getAnalogSignal(this);
        float var2 = 0.98F + var1 * 0.001F;
        this.velocityX *= var2;
        this.velocityY *= 0.0;
        this.velocityZ *= var2;
    }

    @Override
    public int getData(int var1) {
        return 0;
    }

    @Override
    public void setData(int var1, int var2) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public boolean isLocked() {
        return false;
    }

    @Override
    public void setLock(InventoryLock var1) {
    }

    @Override
    public InventoryLock getLock() {
        return InventoryLock.NONE;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            this.items[var1] = null;
        }
    }
}


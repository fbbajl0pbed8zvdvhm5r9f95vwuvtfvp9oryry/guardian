package net.minecraft.entity.vehicle;

import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.world.World;

public abstract class StorageMinecartEntity extends AbstractMinecartEntity implements Inventory {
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

        for (int var2 = 0; var2 < this.getInvSize(); var2++) {
            ItemStack var3 = this.getInvStack(var2);
            if (var3 != null) {
                float var4 = this.random.nextFloat() * 0.8F + 0.1F;
                float var5 = this.random.nextFloat() * 0.8F + 0.1F;
                float var6 = this.random.nextFloat() * 0.8F + 0.1F;

                while (var3.count > 0) {
                    int var7 = this.random.nextInt(21) + 10;
                    if (var7 > var3.count) {
                        var7 = var3.count;
                    }

                    var3.count -= var7;
                    ItemEntity var8 = new ItemEntity(
                        this.world, this.x + var4, this.y + var5, this.z + var6, new ItemStack(var3.getItem(), var7, var3.getData())
                    );
                    float var9 = 0.05F;
                    var8.velocityX = (float)this.random.nextGaussian() * var9;
                    var8.velocityY = (float)this.random.nextGaussian() * var9 + 0.2F;
                    var8.velocityZ = (float)this.random.nextGaussian() * var9;
                    this.world.spawnEntity(var8);
                }
            }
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
    public void method_2390() {
    }

    @Override
    public void method_2387() {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public String getInvName() {
        return this.hasCustomName() ? this.method_5427() : "container.minecart";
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
            for (int var1 = 0; var1 < this.getInvSize(); var1++) {
                ItemStack var2 = this.getInvStack(var1);
                if (var2 != null) {
                    float var3 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var4 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var5 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var2.count > 0) {
                        int var6 = this.random.nextInt(21) + 10;
                        if (var6 > var2.count) {
                            var6 = var2.count;
                        }

                        var2.count -= var6;
                        ItemEntity var7 = new ItemEntity(
                            this.world, this.x + var3, this.y + var4, this.z + var5, new ItemStack(var2.getItem(), var6, var2.getData())
                        );
                        if (var2.hasNbt()) {
                            var7.getItemStack().setNbt((NbtCompound)var2.getNbt().copy());
                        }

                        float var8 = 0.05F;
                        var7.velocityX = (float)this.random.nextGaussian() * var8;
                        var7.velocityY = (float)this.random.nextGaussian() * var8 + 0.2F;
                        var7.velocityZ = (float)this.random.nextGaussian() * var8;
                        this.world.spawnEntity(var7);
                    }
                }
            }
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
}


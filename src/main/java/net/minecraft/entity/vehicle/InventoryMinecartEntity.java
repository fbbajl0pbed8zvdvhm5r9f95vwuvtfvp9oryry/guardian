package net.minecraft.entity.vehicle;

import net.minecraft.block.Block;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;

public class InventoryMinecartEntity extends MinecartEntity implements Inventory {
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

        for (int var2 = 0; var2 < this.getSize(); var2++) {
            ItemStack var3 = this.getItem(var2);
            if (var3 != null) {
                float var4 = this.random.nextFloat() * 0.8F + 0.1F;
                float var5 = this.random.nextFloat() * 0.8F + 0.1F;
                float var6 = this.random.nextFloat() * 0.8F + 0.1F;

                while (var3.size > 0) {
                    int var7 = this.random.nextInt(21) + 10;
                    if (var7 > var3.size) {
                        var7 = var3.size;
                    }

                    var3.size -= var7;
                    ItemEntity var8 = new ItemEntity(this.world, this.x + var4, this.y + var5, this.z + var6, new ItemStack(var3.id, var7, var3.getMetadata()));
                    float var9 = 0.05F;
                    var8.velocityX = (float)this.random.nextGaussian() * var9;
                    var8.velocityY = (float)this.random.nextGaussian() * var9 + 0.2F;
                    var8.velocityZ = (float)this.random.nextGaussian() * var9;
                    this.world.addEntity(var8);
                }
            }
        }

        this.dropItem(Block.CHEST.id, 1, 0.0F);
    }

    @Override
    public int getSize() {
        return 27;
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
    public String getInventoryName() {
        return "container.minecart";
    }

    @Override
    public boolean hasCustomName() {
        return false;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.removed ? false : !(var1.squaredDistanceTo(this) > 64.0);
    }

    @Override
    public void onOpen() {
    }

    @Override
    public void onClose() {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void changeDimension(int var1) {
        this.dropContents = false;
        super.changeDimension(var1);
    }

    @Override
    public void remove() {
        if (this.dropContents) {
            for (int var1 = 0; var1 < this.getSize(); var1++) {
                ItemStack var2 = this.getItem(var1);
                if (var2 != null) {
                    float var3 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var4 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var5 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var2.size > 0) {
                        int var6 = this.random.nextInt(21) + 10;
                        if (var6 > var2.size) {
                            var6 = var2.size;
                        }

                        var2.size -= var6;
                        ItemEntity var7 = new ItemEntity(
                            this.world, this.x + var3, this.y + var4, this.z + var5, new ItemStack(var2.id, var6, var2.getMetadata())
                        );
                        if (var2.hasNbt()) {
                            var7.getItem().setNbt((NbtCompound)var2.getNbt().copy());
                        }

                        float var8 = 0.05F;
                        var7.velocityX = (float)this.random.nextGaussian() * var8;
                        var7.velocityY = (float)this.random.nextGaussian() * var8 + 0.2F;
                        var7.velocityZ = (float)this.random.nextGaussian() * var8;
                        this.world.addEntity(var7);
                    }
                }
            }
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
        NbtList var2 = var1.getList("Items");
        this.items = new ItemStack[this.getSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var2.get(var3);
            int var5 = var4.getByte("Slot") & 255;
            if (var5 >= 0 && var5 < this.items.length) {
                this.items[var5] = ItemStack.fromNbt(var4);
            }
        }
    }

    @Override
    public boolean interact(PlayerEntity var1) {
        if (!this.world.isMultiplayer) {
            var1.openChestMenu(this);
        }

        return true;
    }

    @Override
    public int getMinecartType() {
        return 1;
    }

    @Override
    public Block getDefaultDisplayBlock() {
        return Block.CHEST;
    }

    @Override
    public int getDefaultDisplayBlockOffset() {
        return 8;
    }
}


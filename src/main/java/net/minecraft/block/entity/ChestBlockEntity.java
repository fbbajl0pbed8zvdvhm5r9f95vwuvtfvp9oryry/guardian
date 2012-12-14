package net.minecraft.block.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.util.math.Box;

public class ChestBlockEntity extends BlockEntity implements Inventory {
    private ItemStack[] inventoryStacks = new ItemStack[36];
    public boolean neighborChestsChecked = false;
    public ChestBlockEntity neighborChestNorth;
    public ChestBlockEntity neighborChestEast;
    public ChestBlockEntity neighborChestWest;
    public ChestBlockEntity neighborChestSouth;
    public float animationAngle;
    public float animationAnglePrev;
    public int viewerCount;
    private int ticksOpen;

    @Override
    public int getInvSize() {
        return 27;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.inventoryStacks[var1];
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.inventoryStacks[var1] != null) {
            if (this.inventoryStacks[var1].count <= var2) {
                ItemStack var4 = this.inventoryStacks[var1];
                this.inventoryStacks[var1] = null;
                this.markDirty();
                return var4;
            }

            ItemStack var3 = this.inventoryStacks[var1].split(var2);
            if (this.inventoryStacks[var1].count == 0) {
                this.inventoryStacks[var1] = null;
            }

            this.markDirty();
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.inventoryStacks[var1] != null) {
            ItemStack var2 = this.inventoryStacks[var1];
            this.inventoryStacks[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.inventoryStacks[var1] = var2;
        if (var2 != null && var2.count > this.getInvMaxStackAmount()) {
            var2.count = this.getInvMaxStackAmount();
        }

        this.markDirty();
    }

    @Override
    public String getInvName() {
        return "container.chest";
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        NbtList var2 = var1.getList("Items");
        this.inventoryStacks = new ItemStack[this.getInvSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = (NbtCompound)var2.getItem(var3);
            int var5 = var4.getByte("Slot") & 255;
            if (var5 >= 0 && var5 < this.inventoryStacks.length) {
                this.inventoryStacks[var5] = ItemStack.fromNbt(var4);
            }
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.inventoryStacks.length; var3++) {
            if (this.inventoryStacks[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.inventoryStacks[var3].toNbt(var4);
                var2.addItem(var4);
            }
        }

        var1.put("Items", var2);
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.world.getBlockEntity(this.x, this.y, this.z) != this ? false : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public void resetBlock() {
        super.resetBlock();
        this.neighborChestsChecked = false;
    }

    private void method_4205(ChestBlockEntity var1, int var2) {
        if (var1.isRemoved()) {
            this.neighborChestsChecked = false;
        } else if (this.neighborChestsChecked) {
            switch (var2) {
                case 0:
                    if (this.neighborChestSouth != var1) {
                        this.neighborChestsChecked = false;
                    }
                    break;
                case 1:
                    if (this.neighborChestWest != var1) {
                        this.neighborChestsChecked = false;
                    }
                    break;
                case 2:
                    if (this.neighborChestNorth != var1) {
                        this.neighborChestsChecked = false;
                    }
                    break;
                case 3:
                    if (this.neighborChestEast != var1) {
                        this.neighborChestsChecked = false;
                    }
            }
        }
    }

    public void checkNeighborChests() {
        if (!this.neighborChestsChecked) {
            this.neighborChestsChecked = true;
            this.neighborChestNorth = null;
            this.neighborChestEast = null;
            this.neighborChestWest = null;
            this.neighborChestSouth = null;
            if (this.world.getBlock(this.x - 1, this.y, this.z) == Block.field_407.id) {
                this.neighborChestWest = (ChestBlockEntity)this.world.getBlockEntity(this.x - 1, this.y, this.z);
            }

            if (this.world.getBlock(this.x + 1, this.y, this.z) == Block.field_407.id) {
                this.neighborChestEast = (ChestBlockEntity)this.world.getBlockEntity(this.x + 1, this.y, this.z);
            }

            if (this.world.getBlock(this.x, this.y, this.z - 1) == Block.field_407.id) {
                this.neighborChestNorth = (ChestBlockEntity)this.world.getBlockEntity(this.x, this.y, this.z - 1);
            }

            if (this.world.getBlock(this.x, this.y, this.z + 1) == Block.field_407.id) {
                this.neighborChestSouth = (ChestBlockEntity)this.world.getBlockEntity(this.x, this.y, this.z + 1);
            }

            if (this.neighborChestNorth != null) {
                this.neighborChestNorth.method_4205(this, 0);
            }

            if (this.neighborChestSouth != null) {
                this.neighborChestSouth.method_4205(this, 2);
            }

            if (this.neighborChestEast != null) {
                this.neighborChestEast.method_4205(this, 1);
            }

            if (this.neighborChestWest != null) {
                this.neighborChestWest.method_4205(this, 3);
            }
        }
    }

    @Override
    public void method_545() {
        super.method_545();
        this.checkNeighborChests();
        this.ticksOpen++;
        if (!this.world.isClient && this.viewerCount != 0 && (this.ticksOpen + this.x + this.y + this.z) % 200 == 0) {
            this.viewerCount = 0;
            float var1 = 5.0F;

            for (PlayerEntity var4 : this.world
                .getEntitiesInBox(
                    PlayerEntity.class,
                    Box.getLocalPool().getOrCreate(this.x - var1, this.y - var1, this.z - var1, this.x + 1 + var1, this.y + 1 + var1, this.z + 1 + var1)
                )) {
                if (var4.openScreenHandler instanceof ChestScreenHandler) {
                    Inventory var5 = ((ChestScreenHandler)var4.openScreenHandler).getInventory();
                    if (var5 == this || var5 instanceof DoubleInventory && ((DoubleInventory)var5).isPart(this)) {
                        this.viewerCount++;
                    }
                }
            }
        }

        this.animationAnglePrev = this.animationAngle;
        float var8 = 0.1F;
        if (this.viewerCount > 0 && this.animationAngle == 0.0F && this.neighborChestNorth == null && this.neighborChestWest == null) {
            double var9 = this.x + 0.5;
            double var12 = this.z + 0.5;
            if (this.neighborChestSouth != null) {
                var12 += 0.5;
            }

            if (this.neighborChestEast != null) {
                var9 += 0.5;
            }

            this.world.playSound(var9, this.y + 0.5, var12, "random.chestopen", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (this.viewerCount == 0 && this.animationAngle > 0.0F || this.viewerCount > 0 && this.animationAngle < 1.0F) {
            float var10 = this.animationAngle;
            if (this.viewerCount > 0) {
                this.animationAngle += var8;
            } else {
                this.animationAngle -= var8;
            }

            if (this.animationAngle > 1.0F) {
                this.animationAngle = 1.0F;
            }

            float var11 = 0.5F;
            if (this.animationAngle < var11 && var10 >= var11 && this.neighborChestNorth == null && this.neighborChestWest == null) {
                double var13 = this.x + 0.5;
                double var6 = this.z + 0.5;
                if (this.neighborChestSouth != null) {
                    var6 += 0.5;
                }

                if (this.neighborChestEast != null) {
                    var13 += 0.5;
                }

                this.world.playSound(var13, this.y + 0.5, var6, "random.chestclosed", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
            }

            if (this.animationAngle < 0.0F) {
                this.animationAngle = 0.0F;
            }
        }
    }

    @Override
    public void method_540(int var1, int var2) {
        if (var1 == 1) {
            this.viewerCount = var2;
        }
    }

    @Override
    public void method_2390() {
        this.viewerCount++;
        this.world.method_3654(this.x, this.y, this.z, Block.field_407.id, 1, this.viewerCount);
    }

    @Override
    public void method_2387() {
        this.viewerCount--;
        this.world.method_3654(this.x, this.y, this.z, Block.field_407.id, 1, this.viewerCount);
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        this.resetBlock();
        this.checkNeighborChests();
    }
}


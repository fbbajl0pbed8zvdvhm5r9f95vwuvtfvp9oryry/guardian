package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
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
    public boolean neighborChestsChecked;
    public ChestBlockEntity neighborChestNorth;
    public ChestBlockEntity neighborChestEast;
    public ChestBlockEntity neighborChestWest;
    public ChestBlockEntity neighborChestSouth;
    public float animationAngle;
    public float animationAnglePrev;
    public int viewerCount;
    private int ticksOpen;
    private int type;
    private String translationKey;

    public ChestBlockEntity() {
        this.type = -1;
    }

    @Environment(EnvType.CLIENT)
    public ChestBlockEntity(int var1) {
        this.type = var1;
    }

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
        return this.hasCustomName() ? this.translationKey : "container.chest";
    }

    @Override
    public boolean hasCustomName() {
        return this.translationKey != null && this.translationKey.length() > 0;
    }

    public void setTranslationKeyName(String var1) {
        this.translationKey = var1;
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.inventoryStacks = new ItemStack[this.getInvSize()];
        if (var1.contains("CustomName", 8)) {
            this.translationKey = var1.getString("CustomName");
        }

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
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
                var2.add(var4);
            }
        }

        var1.put("Items", var2);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.translationKey);
        }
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
            if (this.method_4804(this.x - 1, this.y, this.z)) {
                this.neighborChestWest = (ChestBlockEntity)this.world.getBlockEntity(this.x - 1, this.y, this.z);
            }

            if (this.method_4804(this.x + 1, this.y, this.z)) {
                this.neighborChestEast = (ChestBlockEntity)this.world.getBlockEntity(this.x + 1, this.y, this.z);
            }

            if (this.method_4804(this.x, this.y, this.z - 1)) {
                this.neighborChestNorth = (ChestBlockEntity)this.world.getBlockEntity(this.x, this.y, this.z - 1);
            }

            if (this.method_4804(this.x, this.y, this.z + 1)) {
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

    private boolean method_4804(int var1, int var2, int var3) {
        if (this.world == null) {
            return false;
        }

        Block var4 = this.world.getBlock(var1, var2, var3);
        return var4 instanceof ChestBlock && ((ChestBlock)var4).type == this.getChestType();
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
                    PlayerEntity.class, Box.of(this.x - var1, this.y - var1, this.z - var1, this.x + 1 + var1, this.y + 1 + var1, this.z + 1 + var1)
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
    public boolean onBlockAction(int var1, int var2) {
        if (var1 == 1) {
            this.viewerCount = var2;
            return true;
        } else {
            return super.onBlockAction(var1, var2);
        }
    }

    @Override
    public void method_2390() {
        if (this.viewerCount < 0) {
            this.viewerCount = 0;
        }

        this.viewerCount++;
        this.world.method_3654(this.x, this.y, this.z, this.getBlock(), 1, this.viewerCount);
        this.world.notifyOfNeighborChange(this.x, this.y, this.z, this.getBlock());
        this.world.notifyOfNeighborChange(this.x, this.y - 1, this.z, this.getBlock());
    }

    @Override
    public void method_2387() {
        if (this.getBlock() instanceof ChestBlock) {
            this.viewerCount--;
            this.world.method_3654(this.x, this.y, this.z, this.getBlock(), 1, this.viewerCount);
            this.world.notifyOfNeighborChange(this.x, this.y, this.z, this.getBlock());
            this.world.notifyOfNeighborChange(this.x, this.y - 1, this.z, this.getBlock());
        }
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        this.resetBlock();
        this.checkNeighborChests();
    }

    public int getChestType() {
        if (this.type == -1) {
            if (this.world == null || !(this.getBlock() instanceof ChestBlock)) {
                return 0;
            }

            this.type = ((ChestBlock)this.getBlock()).type;
        }

        return this.type;
    }
}


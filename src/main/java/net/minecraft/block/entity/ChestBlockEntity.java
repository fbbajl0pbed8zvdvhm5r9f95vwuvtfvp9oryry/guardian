package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.Box;

public class ChestBlockEntity extends BlockEntity implements Inventory {
    private ItemStack[] inventory = new ItemStack[36];
    public boolean doubleChest;
    public ChestBlockEntity northNeighbor;
    public ChestBlockEntity eastNeighbor;
    public ChestBlockEntity westNeighbor;
    public ChestBlockEntity southNeighbor;
    public float animationProgress;
    public float lastAnimationProgress;
    public int viewerCount;
    private int ticks;
    private int chestType;
    private String customName;

    public ChestBlockEntity() {
        this.chestType = -1;
    }

    @Environment(EnvType.CLIENT)
    public ChestBlockEntity(int var1) {
        this.chestType = var1;
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.inventory[var1];
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.inventory[var1] != null) {
            if (this.inventory[var1].size <= var2) {
                ItemStack var4 = this.inventory[var1];
                this.inventory[var1] = null;
                this.markDirty();
                return var4;
            }

            ItemStack var3 = this.inventory[var1].split(var2);
            if (this.inventory[var1].size == 0) {
                this.inventory[var1] = null;
            }

            this.markDirty();
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.inventory[var1] != null) {
            ItemStack var2 = this.inventory[var1];
            this.inventory[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.inventory[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
        }

        this.markDirty();
    }

    @Override
    public String getInventoryName() {
        return this.hasCustomName() ? this.customName : "container.chest";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && this.customName.length() > 0;
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.inventory = new ItemStack[this.getSize()];
        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            int var5 = var4.getByte("Slot") & 255;
            if (var5 >= 0 && var5 < this.inventory.length) {
                this.inventory[var5] = ItemStack.fromNbt(var4);
            }
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.inventory.length; var3++) {
            if (this.inventory[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.inventory[var3].writeNbt(var4);
                var2.addElement(var4);
            }
        }

        var1.put("Items", var2);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlockEntity(this.x, this.y, this.z) != this ? false : !(var1.squaredDistanceTo(this.x + 0.5, this.y + 0.5, this.z + 0.5) > 64.0);
    }

    @Override
    public void clearBlockCache() {
        super.clearBlockCache();
        this.doubleChest = false;
    }

    private void combineWithNeighbor(ChestBlockEntity var1, int var2) {
        if (var1.isRemoved()) {
            this.doubleChest = false;
        } else if (this.doubleChest) {
            switch (var2) {
                case 0:
                    if (this.southNeighbor != var1) {
                        this.doubleChest = false;
                    }
                    break;
                case 1:
                    if (this.westNeighbor != var1) {
                        this.doubleChest = false;
                    }
                    break;
                case 2:
                    if (this.northNeighbor != var1) {
                        this.doubleChest = false;
                    }
                    break;
                case 3:
                    if (this.eastNeighbor != var1) {
                        this.doubleChest = false;
                    }
            }
        }
    }

    public void updateShape() {
        if (!this.doubleChest) {
            this.doubleChest = true;
            this.northNeighbor = null;
            this.eastNeighbor = null;
            this.westNeighbor = null;
            this.southNeighbor = null;
            if (this.isChestOfSameType(this.x - 1, this.y, this.z)) {
                this.westNeighbor = (ChestBlockEntity)this.world.getBlockEntity(this.x - 1, this.y, this.z);
            }

            if (this.isChestOfSameType(this.x + 1, this.y, this.z)) {
                this.eastNeighbor = (ChestBlockEntity)this.world.getBlockEntity(this.x + 1, this.y, this.z);
            }

            if (this.isChestOfSameType(this.x, this.y, this.z - 1)) {
                this.northNeighbor = (ChestBlockEntity)this.world.getBlockEntity(this.x, this.y, this.z - 1);
            }

            if (this.isChestOfSameType(this.x, this.y, this.z + 1)) {
                this.southNeighbor = (ChestBlockEntity)this.world.getBlockEntity(this.x, this.y, this.z + 1);
            }

            if (this.northNeighbor != null) {
                this.northNeighbor.combineWithNeighbor(this, 0);
            }

            if (this.southNeighbor != null) {
                this.southNeighbor.combineWithNeighbor(this, 2);
            }

            if (this.eastNeighbor != null) {
                this.eastNeighbor.combineWithNeighbor(this, 1);
            }

            if (this.westNeighbor != null) {
                this.westNeighbor.combineWithNeighbor(this, 3);
            }
        }
    }

    private boolean isChestOfSameType(int var1, int var2, int var3) {
        Block var4 = this.world.getBlock(var1, var2, var3);
        return var4 != null && var4 instanceof ChestBlock ? ((ChestBlock)var4).type == this.getChestType() : false;
    }

    @Override
    public void tick() {
        super.tick();
        this.updateShape();
        this.ticks++;
        if (!this.world.isMultiplayer && this.viewerCount != 0 && (this.ticks + this.x + this.y + this.z) % 200 == 0) {
            this.viewerCount = 0;
            float var1 = 5.0F;

            for (PlayerEntity var4 : this.world
                .getEntitiesOfType(
                    PlayerEntity.class,
                    Box.getPool().create(this.x - var1, this.y - var1, this.z - var1, this.x + 1 + var1, this.y + 1 + var1, this.z + 1 + var1)
                )) {
                if (var4.menu instanceof ChestMenu) {
                    Inventory var5 = ((ChestMenu)var4.menu).getChest();
                    if (var5 == this || var5 instanceof DoubleInventory && ((DoubleInventory)var5).contains(this)) {
                        this.viewerCount++;
                    }
                }
            }
        }

        this.lastAnimationProgress = this.animationProgress;
        float var8 = 0.1F;
        if (this.viewerCount > 0 && this.animationProgress == 0.0F && this.northNeighbor == null && this.westNeighbor == null) {
            double var9 = this.x + 0.5;
            double var12 = this.z + 0.5;
            if (this.southNeighbor != null) {
                var12 += 0.5;
            }

            if (this.eastNeighbor != null) {
                var9 += 0.5;
            }

            this.world.playSound(var9, this.y + 0.5, var12, "random.chestopen", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F, SoundCategory.BLOCKS);
        }

        if (this.viewerCount == 0 && this.animationProgress > 0.0F || this.viewerCount > 0 && this.animationProgress < 1.0F) {
            float var10 = this.animationProgress;
            if (this.viewerCount > 0) {
                this.animationProgress += var8;
            } else {
                this.animationProgress -= var8;
            }

            if (this.animationProgress > 1.0F) {
                this.animationProgress = 1.0F;
            }

            float var11 = 0.5F;
            if (this.animationProgress < var11 && var10 >= var11 && this.northNeighbor == null && this.westNeighbor == null) {
                double var13 = this.x + 0.5;
                double var6 = this.z + 0.5;
                if (this.southNeighbor != null) {
                    var6 += 0.5;
                }

                if (this.eastNeighbor != null) {
                    var13 += 0.5;
                }

                this.world.playSound(var13, this.y + 0.5, var6, "random.chestclosed", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F, SoundCategory.BLOCKS);
            }

            if (this.animationProgress < 0.0F) {
                this.animationProgress = 0.0F;
            }
        }
    }

    @Override
    public boolean doEvent(int var1, int var2) {
        if (var1 == 1) {
            this.viewerCount = var2;
            return true;
        } else {
            return super.doEvent(var1, var2);
        }
    }

    @Override
    public void onOpen() {
        if (this.viewerCount < 0) {
            this.viewerCount = 0;
        }

        this.viewerCount++;
        this.world.addBlockEvent(this.x, this.y, this.z, this.getBlock(), 1, this.viewerCount);
        this.world.updateNeighbors(this.x, this.y, this.z, this.getBlock());
        this.world.updateNeighbors(this.x, this.y - 1, this.z, this.getBlock());
    }

    @Override
    public void onClose() {
        if (this.getBlock() != null && this.getBlock() instanceof ChestBlock) {
            this.viewerCount--;
            this.world.addBlockEvent(this.x, this.y, this.z, this.getBlock(), 1, this.viewerCount);
            this.world.updateNeighbors(this.x, this.y, this.z, this.getBlock());
            this.world.updateNeighbors(this.x, this.y - 1, this.z, this.getBlock());
        }
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        this.clearBlockCache();
        this.updateShape();
    }

    public int getChestType() {
        if (this.chestType == -1) {
            if (this.world == null || !(this.getBlock() instanceof ChestBlock)) {
                return 0;
            }

            this.chestType = ((ChestBlock)this.getBlock()).type;
        }

        return this.chestType;
    }
}


package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class ChestBlockEntity extends InventoryBlockEntity implements Tickable, Inventory {
    private ItemStack[] inventory = new ItemStack[27];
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
    public String getName() {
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
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void clearBlockCache() {
        super.clearBlockCache();
        this.doubleChest = false;
    }

    private void combineWithNeighbor(ChestBlockEntity var1, Direction var2) {
        if (var1.isRemoved()) {
            this.doubleChest = false;
        } else if (this.doubleChest) {
            switch (var2) {
                case NORTH:
                    if (this.northNeighbor != var1) {
                        this.doubleChest = false;
                    }
                    break;
                case SOUTH:
                    if (this.southNeighbor != var1) {
                        this.doubleChest = false;
                    }
                    break;
                case EAST:
                    if (this.eastNeighbor != var1) {
                        this.doubleChest = false;
                    }
                    break;
                case WEST:
                    if (this.westNeighbor != var1) {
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
            if (this.isChestOfSameType(this.pos.west())) {
                this.westNeighbor = (ChestBlockEntity)this.world.getBlockEntity(this.pos.west());
            }

            if (this.isChestOfSameType(this.pos.east())) {
                this.eastNeighbor = (ChestBlockEntity)this.world.getBlockEntity(this.pos.east());
            }

            if (this.isChestOfSameType(this.pos.north())) {
                this.northNeighbor = (ChestBlockEntity)this.world.getBlockEntity(this.pos.north());
            }

            if (this.isChestOfSameType(this.pos.south())) {
                this.southNeighbor = (ChestBlockEntity)this.world.getBlockEntity(this.pos.south());
            }

            if (this.northNeighbor != null) {
                this.northNeighbor.combineWithNeighbor(this, Direction.SOUTH);
            }

            if (this.southNeighbor != null) {
                this.southNeighbor.combineWithNeighbor(this, Direction.NORTH);
            }

            if (this.eastNeighbor != null) {
                this.eastNeighbor.combineWithNeighbor(this, Direction.WEST);
            }

            if (this.westNeighbor != null) {
                this.westNeighbor.combineWithNeighbor(this, Direction.EAST);
            }
        }
    }

    private boolean isChestOfSameType(BlockPos var1) {
        if (this.world == null) {
            return false;
        }

        Block var2 = this.world.getBlockState(var1).getBlock();
        return var2 instanceof ChestBlock && ((ChestBlock)var2).type == this.getChestType();
    }

    @Override
    public void tick() {
        this.updateShape();
        int var1 = this.pos.getX();
        int var2 = this.pos.getY();
        int var3 = this.pos.getZ();
        this.ticks++;
        if (!this.world.isClient && this.viewerCount != 0 && (this.ticks + var1 + var2 + var3) % 200 == 0) {
            this.viewerCount = 0;
            float var4 = 5.0F;

            for (PlayerEntity var7 : this.world
                .getEntitiesOfType(PlayerEntity.class, new Box(var1 - var4, var2 - var4, var3 - var4, var1 + 1 + var4, var2 + 1 + var4, var3 + 1 + var4))) {
                if (var7.menu instanceof ChestMenu) {
                    Inventory var8 = ((ChestMenu)var7.menu).getChest();
                    if (var8 == this || var8 instanceof DoubleInventory && ((DoubleInventory)var8).contains(this)) {
                        this.viewerCount++;
                    }
                }
            }
        }

        this.lastAnimationProgress = this.animationProgress;
        float var11 = 0.1F;
        if (this.viewerCount > 0 && this.animationProgress == 0.0F && this.northNeighbor == null && this.westNeighbor == null) {
            double var12 = var1 + 0.5;
            double var15 = var3 + 0.5;
            if (this.southNeighbor != null) {
                var15 += 0.5;
            }

            if (this.eastNeighbor != null) {
                var12 += 0.5;
            }

            this.world.playSound(var12, var2 + 0.5, var15, "random.chestopen", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (this.viewerCount == 0 && this.animationProgress > 0.0F || this.viewerCount > 0 && this.animationProgress < 1.0F) {
            float var13 = this.animationProgress;
            if (this.viewerCount > 0) {
                this.animationProgress += var11;
            } else {
                this.animationProgress -= var11;
            }

            if (this.animationProgress > 1.0F) {
                this.animationProgress = 1.0F;
            }

            float var14 = 0.5F;
            if (this.animationProgress < var14 && var13 >= var14 && this.northNeighbor == null && this.westNeighbor == null) {
                double var16 = var1 + 0.5;
                double var9 = var3 + 0.5;
                if (this.southNeighbor != null) {
                    var9 += 0.5;
                }

                if (this.eastNeighbor != null) {
                    var16 += 0.5;
                }

                this.world.playSound(var16, var2 + 0.5, var9, "random.chestclosed", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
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
    public void onOpen(PlayerEntity var1) {
        if (!var1.isSpectator()) {
            if (this.viewerCount < 0) {
                this.viewerCount = 0;
            }

            this.viewerCount++;
            this.world.addBlockEvent(this.pos, this.getBlock(), 1, this.viewerCount);
            this.world.updateNeighbors(this.pos, this.getBlock());
            this.world.updateNeighbors(this.pos.down(), this.getBlock());
        }
    }

    @Override
    public void onClose(PlayerEntity var1) {
        if (!var1.isSpectator() && this.getBlock() instanceof ChestBlock) {
            this.viewerCount--;
            this.world.addBlockEvent(this.pos, this.getBlock(), 1, this.viewerCount);
            this.world.updateNeighbors(this.pos, this.getBlock());
            this.world.updateNeighbors(this.pos.down(), this.getBlock());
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

    @Override
    public String getMenuType() {
        return "minecraft:chest";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new ChestMenu(var1, this, var2);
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
    public void clear() {
        for (int var1 = 0; var1 < this.inventory.length; var1++) {
            this.inventory[var1] = null;
        }
    }
}


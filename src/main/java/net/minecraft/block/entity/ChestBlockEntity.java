package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class ChestBlockEntity extends LockableContainerBlockEntity implements Tickable, Inventory {
    private ItemStack[] inventoryStacks = new ItemStack[27];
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
    public String getTranslationKey() {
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
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void resetBlock() {
        super.resetBlock();
        this.neighborChestsChecked = false;
    }

    private void neighborChestSanityCheck(ChestBlockEntity var1, Direction var2) {
        if (var1.isRemoved()) {
            this.neighborChestsChecked = false;
        } else if (this.neighborChestsChecked) {
            switch (var2) {
                case NORTH:
                    if (this.neighborChestNorth != var1) {
                        this.neighborChestsChecked = false;
                    }
                    break;
                case SOUTH:
                    if (this.neighborChestSouth != var1) {
                        this.neighborChestsChecked = false;
                    }
                    break;
                case EAST:
                    if (this.neighborChestEast != var1) {
                        this.neighborChestsChecked = false;
                    }
                    break;
                case WEST:
                    if (this.neighborChestWest != var1) {
                        this.neighborChestsChecked = false;
                    }
            }
        }
    }

    public void checkNeighborChests() {
        if (!this.neighborChestsChecked) {
            this.neighborChestsChecked = true;
            this.neighborChestWest = this.getNeighborChest(Direction.WEST);
            this.neighborChestEast = this.getNeighborChest(Direction.EAST);
            this.neighborChestNorth = this.getNeighborChest(Direction.NORTH);
            this.neighborChestSouth = this.getNeighborChest(Direction.SOUTH);
        }
    }

    protected ChestBlockEntity getNeighborChest(Direction var1) {
        BlockPos var2 = this.pos.offset(var1);
        if (this.isChest(var2)) {
            BlockEntity var3 = this.world.getBlockEntity(var2);
            if (var3 instanceof ChestBlockEntity) {
                ChestBlockEntity var4 = (ChestBlockEntity)var3;
                var4.neighborChestSanityCheck(this, var1.getOpposite());
                return var4;
            }
        }

        return null;
    }

    private boolean isChest(BlockPos var1) {
        if (this.world == null) {
            return false;
        }

        Block var2 = this.world.getBlockState(var1).getBlock();
        return var2 instanceof ChestBlock && ((ChestBlock)var2).type == this.getChestType();
    }

    @Override
    public void tick() {
        this.checkNeighborChests();
        int var1 = this.pos.getX();
        int var2 = this.pos.getY();
        int var3 = this.pos.getZ();
        this.ticksOpen++;
        if (!this.world.isClient && this.viewerCount != 0 && (this.ticksOpen + var1 + var2 + var3) % 200 == 0) {
            this.viewerCount = 0;
            float var4 = 5.0F;

            for (PlayerEntity var7 : this.world
                .getEntitiesInBox(PlayerEntity.class, new Box(var1 - var4, var2 - var4, var3 - var4, var1 + 1 + var4, var2 + 1 + var4, var3 + 1 + var4))) {
                if (var7.openScreenHandler instanceof ChestScreenHandler) {
                    Inventory var8 = ((ChestScreenHandler)var7.openScreenHandler).getInventory();
                    if (var8 == this || var8 instanceof DoubleInventory && ((DoubleInventory)var8).isPart(this)) {
                        this.viewerCount++;
                    }
                }
            }
        }

        this.animationAnglePrev = this.animationAngle;
        float var11 = 0.1F;
        if (this.viewerCount > 0 && this.animationAngle == 0.0F && this.neighborChestNorth == null && this.neighborChestWest == null) {
            double var12 = var1 + 0.5;
            double var15 = var3 + 0.5;
            if (this.neighborChestSouth != null) {
                var15 += 0.5;
            }

            if (this.neighborChestEast != null) {
                var12 += 0.5;
            }

            this.world.playSound(var12, var2 + 0.5, var15, "random.chestopen", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (this.viewerCount == 0 && this.animationAngle > 0.0F || this.viewerCount > 0 && this.animationAngle < 1.0F) {
            float var13 = this.animationAngle;
            if (this.viewerCount > 0) {
                this.animationAngle += var11;
            } else {
                this.animationAngle -= var11;
            }

            if (this.animationAngle > 1.0F) {
                this.animationAngle = 1.0F;
            }

            float var14 = 0.5F;
            if (this.animationAngle < var14 && var13 >= var14 && this.neighborChestNorth == null && this.neighborChestWest == null) {
                double var16 = var1 + 0.5;
                double var9 = var3 + 0.5;
                if (this.neighborChestSouth != null) {
                    var9 += 0.5;
                }

                if (this.neighborChestEast != null) {
                    var16 += 0.5;
                }

                this.world.playSound(var16, var2 + 0.5, var9, "random.chestclosed", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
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
    public void onInvOpen(PlayerEntity var1) {
        if (!var1.isSpectator()) {
            if (this.viewerCount < 0) {
                this.viewerCount = 0;
            }

            this.viewerCount++;
            this.world.addBlockAction(this.pos, this.getBlock(), 1, this.viewerCount);
            this.world.updateNeighborsAlways(this.pos, this.getBlock());
            this.world.updateNeighborsAlways(this.pos.down(), this.getBlock());
        }
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
        if (!var1.isSpectator() && this.getBlock() instanceof ChestBlock) {
            this.viewerCount--;
            this.world.addBlockAction(this.pos, this.getBlock(), 1, this.viewerCount);
            this.world.updateNeighborsAlways(this.pos, this.getBlock());
            this.world.updateNeighborsAlways(this.pos.down(), this.getBlock());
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

    @Override
    public String getId() {
        return "minecraft:chest";
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new ChestScreenHandler(var1, this, var2);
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
    public void clear() {
        for (int var1 = 0; var1 < this.inventoryStacks.length; var1++) {
            this.inventoryStacks[var1] = null;
        }
    }
}


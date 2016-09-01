package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.DoubleInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;

public class ChestBlockEntity extends LootInventoryBlockEntity implements Tickable {
    private DefaultedList<ItemStack> inventory = DefaultedList.of(27, ItemStack.EMPTY);
    public boolean doubleChest;
    public ChestBlockEntity northNeighbor;
    public ChestBlockEntity eastNeighbor;
    public ChestBlockEntity westNeighbor;
    public ChestBlockEntity southNeighbor;
    public float animationProgress;
    public float lastAnimationProgress;
    public int viewerCount;
    private int ticks;
    private ChestBlock.Type type;
    private String customName;

    public ChestBlockEntity() {
    }

    public ChestBlockEntity(ChestBlock.Type type) {
        this.type = type;
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack itemStack : this.inventory) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        this.unpackLoot(null);
        return this.inventory.get(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        this.unpackLoot(null);
        ItemStack itemStack = InventoryHelper.split(this.inventory, i, j);
        if (!itemStack.isEmpty()) {
            this.markDirty();
        }

        return itemStack;
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        this.unpackLoot(null);
        return InventoryHelper.remove(this.inventory, i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.unpackLoot(null);
        this.inventory.set(i, itemStack);
        if (itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }

        this.markDirty();
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.chest";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    public void setCustomName(String string) {
        this.customName = string;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix(ChestBlockEntity.class, "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }

        if (!this.readLootTable(nbtCompound)) {
            NbtList nbtList = nbtCompound.getList("Items", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                int j = nbtCompound2.getByte("Slot") & 255;
                if (j >= 0 && j < this.inventory.size()) {
                    this.inventory.set(j, new ItemStack(nbtCompound2));
                }
            }
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.writeLootTable(nbtCompound)) {
            NbtList nbtList = new NbtList();

            for (int i = 0; i < this.inventory.size(); i++) {
                ItemStack itemStack = this.inventory.get(i);
                if (!itemStack.isEmpty()) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putByte("Slot", (byte)i);
                    itemStack.writeNbt(nbtCompound2);
                    nbtList.addElement(nbtCompound2);
                }
            }

            nbtCompound.put("Items", nbtList);
        }

        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }

        return nbtCompound;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void clearBlockCache() {
        super.clearBlockCache();
        this.doubleChest = false;
    }

    private void combineWithNeighbor(ChestBlockEntity chestBlockEntity, Direction direction) {
        if (chestBlockEntity.isRemoved()) {
            this.doubleChest = false;
        } else if (this.doubleChest) {
            switch (direction) {
                case NORTH:
                    if (this.northNeighbor != chestBlockEntity) {
                        this.doubleChest = false;
                    }
                    break;
                case SOUTH:
                    if (this.southNeighbor != chestBlockEntity) {
                        this.doubleChest = false;
                    }
                    break;
                case EAST:
                    if (this.eastNeighbor != chestBlockEntity) {
                        this.doubleChest = false;
                    }
                    break;
                case WEST:
                    if (this.westNeighbor != chestBlockEntity) {
                        this.doubleChest = false;
                    }
            }
        }
    }

    public void updateShape() {
        if (!this.doubleChest) {
            this.doubleChest = true;
            this.westNeighbor = this.findNeighborChest(Direction.WEST);
            this.eastNeighbor = this.findNeighborChest(Direction.EAST);
            this.northNeighbor = this.findNeighborChest(Direction.NORTH);
            this.southNeighbor = this.findNeighborChest(Direction.SOUTH);
        }
    }

    @Nullable
    protected ChestBlockEntity findNeighborChest(Direction direction) {
        BlockPos blockPos = this.pos.offset(direction);
        if (this.isChestOfSameType(blockPos)) {
            BlockEntity blockEntity = this.world.getBlockEntity(blockPos);
            if (blockEntity instanceof ChestBlockEntity) {
                ChestBlockEntity chestBlockEntity = (ChestBlockEntity)blockEntity;
                chestBlockEntity.combineWithNeighbor(this, direction.getOpposite());
                return chestBlockEntity;
            }
        }

        return null;
    }

    private boolean isChestOfSameType(BlockPos blockPos) {
        if (this.world == null) {
            return false;
        }

        Block block = this.world.getBlockState(blockPos).getBlock();
        return block instanceof ChestBlock && ((ChestBlock)block).type == this.getType();
    }

    @Override
    public void tick() {
        this.updateShape();
        int i = this.pos.getX();
        int j = this.pos.getY();
        int k = this.pos.getZ();
        this.ticks++;
        if (!this.world.isClient && this.viewerCount != 0 && (this.ticks + i + j + k) % 200 == 0) {
            this.viewerCount = 0;
            float f = 5.0F;

            for (PlayerEntity playerEntity : this.world
                .getEntitiesOfType(PlayerEntity.class, new Box(i - 5.0F, j - 5.0F, k - 5.0F, i + 1 + 5.0F, j + 1 + 5.0F, k + 1 + 5.0F))) {
                if (playerEntity.menu instanceof ChestMenu) {
                    Inventory inventory = ((ChestMenu)playerEntity.menu).getChest();
                    if (inventory == this || inventory instanceof DoubleInventory && ((DoubleInventory)inventory).contains(this)) {
                        this.viewerCount++;
                    }
                }
            }
        }

        this.lastAnimationProgress = this.animationProgress;
        float g = 0.1F;
        if (this.viewerCount > 0 && this.animationProgress == 0.0F && this.northNeighbor == null && this.westNeighbor == null) {
            double d = i + 0.5;
            double e = k + 0.5;
            if (this.southNeighbor != null) {
                e += 0.5;
            }

            if (this.eastNeighbor != null) {
                d += 0.5;
            }

            this.world.playSound(null, d, j + 0.5, e, SoundEvents.BLOCK_CHEST_OPEN, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (this.viewerCount == 0 && this.animationProgress > 0.0F || this.viewerCount > 0 && this.animationProgress < 1.0F) {
            float h = this.animationProgress;
            if (this.viewerCount > 0) {
                this.animationProgress += 0.1F;
            } else {
                this.animationProgress -= 0.1F;
            }

            if (this.animationProgress > 1.0F) {
                this.animationProgress = 1.0F;
            }

            float l = 0.5F;
            if (this.animationProgress < 0.5F && h >= 0.5F && this.northNeighbor == null && this.westNeighbor == null) {
                double m = i + 0.5;
                double n = k + 0.5;
                if (this.southNeighbor != null) {
                    n += 0.5;
                }

                if (this.eastNeighbor != null) {
                    m += 0.5;
                }

                this.world
                    .playSound(null, m, j + 0.5, n, SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
            }

            if (this.animationProgress < 0.0F) {
                this.animationProgress = 0.0F;
            }
        }
    }

    @Override
    public boolean doEvent(int i, int j) {
        if (i == 1) {
            this.viewerCount = j;
            return true;
        } else {
            return super.doEvent(i, j);
        }
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
        if (!playerEntity.isSpectator()) {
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
    public void onClose(PlayerEntity playerEntity) {
        if (!playerEntity.isSpectator() && this.getBlock() instanceof ChestBlock) {
            this.viewerCount--;
            this.world.addBlockEvent(this.pos, this.getBlock(), 1, this.viewerCount);
            this.world.updateNeighbors(this.pos, this.getBlock());
            this.world.updateNeighbors(this.pos.down(), this.getBlock());
        }
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return true;
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        this.clearBlockCache();
        this.updateShape();
    }

    public ChestBlock.Type getType() {
        if (this.type == null) {
            if (this.world == null || !(this.getBlock() instanceof ChestBlock)) {
                return ChestBlock.Type.BASIC;
            }

            this.type = ((ChestBlock)this.getBlock()).type;
        }

        return this.type;
    }

    @Override
    public String getMenuType() {
        return "minecraft:chest";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        this.unpackLoot(playerEntity);
        return new ChestMenu(playerInventory, this, playerEntity);
    }

    @Override
    public int getData(int i) {
        return 0;
    }

    @Override
    public void setData(int i, int j) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        this.unpackLoot(null);
        this.inventory.clear();
    }
}


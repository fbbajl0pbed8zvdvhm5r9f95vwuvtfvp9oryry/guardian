package net.minecraft.block.entity;

import java.util.Random;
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
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Tickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootTable;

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
    private Identifier f_43164212;
    private long f_33765439;

    public ChestBlockEntity() {
        this.chestType = -1;
    }

    @Environment(EnvType.CLIENT)
    public ChestBlockEntity(int i) {
        this.chestType = i;
    }

    @Override
    public int getSize() {
        return 27;
    }

    @Override
    public ItemStack getItem(int i) {
        this.m_27148622();
        return this.inventory[i];
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        this.m_27148622();
        if (this.inventory[i] != null) {
            if (this.inventory[i].size <= j) {
                ItemStack itemStack = this.inventory[i];
                this.inventory[i] = null;
                this.markDirty();
                return itemStack;
            }

            ItemStack itemStack2 = this.inventory[i].split(j);
            if (this.inventory[i].size == 0) {
                this.inventory[i] = null;
            }

            this.markDirty();
            return itemStack2;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        this.m_27148622();
        if (this.inventory[i] != null) {
            ItemStack itemStack = this.inventory[i];
            this.inventory[i] = null;
            return itemStack;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.m_27148622();
        this.inventory[i] = itemStack;
        if (itemStack != null && itemStack.size > this.getMaxStackSize()) {
            itemStack.size = this.getMaxStackSize();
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

    @Override
    public void readNbt(MinecraftServer minecraftServer, NbtCompound nbtCompound) {
        super.readNbt(minecraftServer, nbtCompound);
        this.inventory = new ItemStack[this.getSize()];
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }

        if (nbtCompound.contains("LootTable", 8)) {
            this.f_43164212 = new Identifier(nbtCompound.getString("LootTable"));
            this.f_33765439 = nbtCompound.getLong("LootTableSeed");
        } else {
            NbtList nbtList = nbtCompound.getList("Items", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                int j = nbtCompound2.getByte("Slot") & 255;
                if (j >= 0 && j < this.inventory.length) {
                    this.inventory[j] = ItemStack.fromNbt(nbtCompound2);
                }
            }
        }
    }

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (this.f_43164212 != null) {
            nbtCompound.putString("LootTable", this.f_43164212.toString());
            if (this.f_33765439 != 0L) {
                nbtCompound.putLong("LootTableSeed", this.f_33765439);
            }
        } else {
            NbtList nbtList = new NbtList();

            for (int i = 0; i < this.inventory.length; i++) {
                if (this.inventory[i] != null) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putByte("Slot", (byte)i);
                    this.inventory[i].writeNbt(nbtCompound2);
                    nbtList.addElement(nbtCompound2);
                }
            }

            nbtCompound.put("Items", nbtList);
        }

        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }
    }

    public void m_27148622() {
        if (this.f_43164212 != null) {
            LootTable lootTable = this.world.getLootTables().get(this.f_43164212);
            this.f_43164212 = null;
            Random random;
            if (this.f_33765439 == 0L) {
                random = new Random();
            } else {
                random = new Random(this.f_33765439);
            }

            lootTable.fill(this, random, 0.0F, new LootContext.Builder(this.world.getLootTables()).build());
        }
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
        return block instanceof ChestBlock && ((ChestBlock)block).type == this.getChestType();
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

            for (PlayerEntity playerEntity : this.world.getEntitiesOfType(PlayerEntity.class, new Box(i - f, j - f, k - f, i + 1 + f, j + 1 + f, k + 1 + f))) {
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

            this.world.playSound(d, j + 0.5, e, SoundEvents.BLOCK_CHEST_OPEN, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (this.viewerCount == 0 && this.animationProgress > 0.0F || this.viewerCount > 0 && this.animationProgress < 1.0F) {
            float h = this.animationProgress;
            if (this.viewerCount > 0) {
                this.animationProgress += g;
            } else {
                this.animationProgress -= g;
            }

            if (this.animationProgress > 1.0F) {
                this.animationProgress = 1.0F;
            }

            float l = 0.5F;
            if (this.animationProgress < l && h >= l && this.northNeighbor == null && this.westNeighbor == null) {
                double m = i + 0.5;
                double n = k + 0.5;
                if (this.southNeighbor != null) {
                    n += 0.5;
                }

                if (this.eastNeighbor != null) {
                    m += 0.5;
                }

                this.world.playSound(m, j + 0.5, n, SoundEvents.BLOCK_CHEST_CLOSE, 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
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
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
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
        this.m_27148622();

        for (int i = 0; i < this.inventory.length; i++) {
            this.inventory[i] = null;
        }
    }

    public void m_55752100(Identifier identifier, long l) {
        this.f_43164212 = identifier;
        this.f_33765439 = l;
    }
}


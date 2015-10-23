package net.minecraft.entity.vehicle;

import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootTable;

public abstract class InventoryMinecartEntity extends MinecartEntity implements LockableMenuProvider {
    private ItemStack[] items = new ItemStack[36];
    private boolean dropContents = true;
    private Identifier lootTableId;
    private long lootSeed;

    public InventoryMinecartEntity(World world) {
        super(world);
    }

    public InventoryMinecartEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    @Override
    public void dropItems(DamageSource damageSource) {
        super.dropItems(damageSource);
        if (this.world.getGameRules().getBoolean("doEntityDrops")) {
            InventoryUtils.dropItems(this.world, this, this);
        }
    }

    @Override
    public ItemStack getItem(int i) {
        this.generateInventoryLoot();
        return this.items[i];
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        this.generateInventoryLoot();
        if (this.items[i] != null) {
            if (this.items[i].size <= j) {
                ItemStack itemStack = this.items[i];
                this.items[i] = null;
                return itemStack;
            }

            ItemStack itemStack2 = this.items[i].split(j);
            if (this.items[i].size == 0) {
                this.items[i] = null;
            }

            return itemStack2;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        this.generateInventoryLoot();
        if (this.items[i] != null) {
            ItemStack itemStack = this.items[i];
            this.items[i] = null;
            return itemStack;
        } else {
            return null;
        }
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.generateInventoryLoot();
        this.items[i] = itemStack;
        if (itemStack != null && itemStack.size > this.getMaxStackSize()) {
            itemStack.size = this.getMaxStackSize();
        }
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.removed ? false : !(playerEntity.squaredDistanceTo(this) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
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
    public Entity changeDimension(int i, BlockPos blockPos) {
        this.dropContents = false;
        return super.changeDimension(i, blockPos);
    }

    @Override
    public void remove() {
        if (this.dropContents) {
            InventoryUtils.dropItems(this.world, this, this);
        }

        super.remove();
    }

    @Override
    public void setDropContents(boolean bl) {
        this.dropContents = bl;
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.lootTableId != null) {
            nbtCompound.putString("LootTable", this.lootTableId.toString());
            if (this.lootSeed != 0L) {
                nbtCompound.putLong("LootTableSeed", this.lootSeed);
            }
        } else {
            NbtList nbtList = new NbtList();

            for (int i = 0; i < this.items.length; i++) {
                if (this.items[i] != null) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putByte("Slot", (byte)i);
                    this.items[i].writeNbt(nbtCompound2);
                    nbtList.addElement(nbtCompound2);
                }
            }

            nbtCompound.put("Items", nbtList);
        }
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.items = new ItemStack[this.getSize()];
        if (nbtCompound.contains("LootTable", 8)) {
            this.lootTableId = new Identifier(nbtCompound.getString("LootTable"));
            this.lootSeed = nbtCompound.getLong("LootTableSeed");
        } else {
            NbtList nbtList = nbtCompound.getList("Items", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                int j = nbtCompound2.getByte("Slot") & 255;
                if (j >= 0 && j < this.items.length) {
                    this.items[j] = ItemStack.fromNbt(nbtCompound2);
                }
            }
        }
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, ItemStack itemStack, InteractionHand interactionHand) {
        if (!this.world.isClient) {
            playerEntity.openChestMenu(this);
        }

        return true;
    }

    @Override
    protected void applySlowdown() {
        int i = 15 - InventoryMenu.getAnalogSignal(this);
        float f = 0.98F + i * 0.001F;
        this.velocityX *= f;
        this.velocityY *= 0.0;
        this.velocityZ *= f;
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
    public boolean isLocked() {
        return false;
    }

    @Override
    public void setLock(InventoryLock inventoryLock) {
    }

    @Override
    public InventoryLock getLock() {
        return InventoryLock.NONE;
    }

    public void generateInventoryLoot() {
        if (this.lootTableId != null) {
            LootTable lootTable = this.world.getLootTables().get(this.lootTableId);
            this.lootTableId = null;
            Random random;
            if (this.lootSeed == 0L) {
                random = new Random();
            } else {
                random = new Random(this.lootSeed);
            }

            lootTable.fill(this, random, 0.0F, new LootContext.Builder(this.world.getLootTables()).build());
        }
    }

    @Override
    public void clear() {
        this.generateInventoryLoot();

        for (int i = 0; i < this.items.length; i++) {
            this.items[i] = null;
        }
    }

    public void setLoot(Identifier identifier, long l) {
        this.lootTableId = identifier;
        this.lootSeed = l;
    }
}


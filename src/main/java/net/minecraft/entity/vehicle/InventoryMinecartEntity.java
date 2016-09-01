package net.minecraft.entity.vehicle;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.Lootable;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootTable;

public abstract class InventoryMinecartEntity extends MinecartEntity implements LockableMenuProvider, Lootable {
    private DefaultedList<ItemStack> items = DefaultedList.of(36, ItemStack.EMPTY);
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
    public boolean isEmpty() {
        for (ItemStack itemStack : this.items) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public ItemStack getItem(int i) {
        this.generateInventoryLoot(null);
        return this.items.get(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        this.generateInventoryLoot(null);
        return InventoryHelper.split(this.items, i, j);
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        this.generateInventoryLoot(null);
        ItemStack itemStack = this.items.get(i);
        if (itemStack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        this.items.set(i, ItemStack.EMPTY);
        return itemStack;
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.generateInventoryLoot(null);
        this.items.set(i, itemStack);
        if (!itemStack.isEmpty() && itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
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
    public int getMaxStackSize() {
        return 64;
    }

    @Nullable
    @Override
    public Entity changeDimension(int i) {
        this.dropContents = false;
        return super.changeDimension(i);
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

    public static void registerSchema(DataFixerUpper dataFixerUpper, Class<?> class_) {
        MinecartEntity.registerSchema(dataFixerUpper, class_);
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix(class_, "Items"));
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

            for (int i = 0; i < this.items.size(); i++) {
                ItemStack itemStack = this.items.get(i);
                if (!itemStack.isEmpty()) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putByte("Slot", (byte)i);
                    itemStack.writeNbt(nbtCompound2);
                    nbtList.addElement(nbtCompound2);
                }
            }

            nbtCompound.put("Items", nbtList);
        }
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.items = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        if (nbtCompound.contains("LootTable", 8)) {
            this.lootTableId = new Identifier(nbtCompound.getString("LootTable"));
            this.lootSeed = nbtCompound.getLong("LootTableSeed");
        } else {
            NbtList nbtList = nbtCompound.getList("Items", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                int j = nbtCompound2.getByte("Slot") & 255;
                if (j >= 0 && j < this.items.size()) {
                    this.items.set(j, new ItemStack(nbtCompound2));
                }
            }
        }
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        if (!this.world.isClient) {
            playerEntity.openChestMenu(this);
        }

        return true;
    }

    @Override
    protected void applySlowdown() {
        float f = 0.98F;
        if (this.lootTableId == null) {
            int i = 15 - InventoryMenu.getAnalogSignal(this);
            f += i * 0.001F;
        }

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

    public void generateInventoryLoot(@Nullable PlayerEntity playerEntity) {
        if (this.lootTableId != null) {
            LootTable lootTable = this.world.getLootTables().get(this.lootTableId);
            this.lootTableId = null;
            Random random;
            if (this.lootSeed == 0L) {
                random = new Random();
            } else {
                random = new Random(this.lootSeed);
            }

            LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.world);
            if (playerEntity != null) {
                builder.setLuck(playerEntity.getLuck());
            }

            lootTable.fill(this, random, builder.build());
        }
    }

    @Override
    public void clear() {
        this.generateInventoryLoot(null);
        this.items.clear();
    }

    public void setLoot(Identifier identifier, long l) {
        this.lootTableId = identifier;
        this.lootSeed = l;
    }

    @Override
    public Identifier getLootTableId() {
        return this.lootTableId;
    }
}


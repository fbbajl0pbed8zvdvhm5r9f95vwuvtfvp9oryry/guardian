package net.minecraft.entity.vehicle;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.InventoryUtils;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_70034155;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.LootTable;

public abstract class InventoryMinecartEntity extends MinecartEntity implements Inventory, NamedMenuProvider {
    private DefaultedList<ItemStack> items = DefaultedList.of(36, ItemStack.EMPTY);
    private boolean dropContents = true;
    @Nullable
    private Identifier lootTableId;
    private long lootSeed;

    protected InventoryMinecartEntity(EntityType<?> entityType, World world) {
        super(entityType, world);
    }

    protected InventoryMinecartEntity(EntityType<?> entityType, double d, double e, double f, World world) {
        super(entityType, world, d, e, f);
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
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (i >= 0 && i < this.getSize()) {
            this.setItem(i, itemStack);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void markDirty() {
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.removed ? false : !(playerEntity.squaredDistanceTo(this) > 64.0);
    }

    @Nullable
    @Override
    public Entity changeDimension(DimensionType dimensionType) {
        this.dropContents = false;
        return super.changeDimension(dimensionType);
    }

    @Override
    public void remove() {
        if (!this.world.isClient && this.dropContents) {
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
            InventoryHelper.toNbt(nbtCompound, this.items);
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
            InventoryHelper.fromNbt(nbtCompound, this.items);
        }
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        playerEntity.m_82890790(this);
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

    public void generateInventoryLoot(@Nullable PlayerEntity playerEntity) {
        if (this.lootTableId != null && this.world.getServer() != null) {
            LootTable lootTable = this.world.getServer().getLootTables().get(this.lootTableId);
            this.lootTableId = null;
            LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.world)
                .setParameter(LootContextParameters.POSITION, new BlockPos(this))
                .setOptionalRandomSeed(this.lootSeed);
            if (playerEntity != null) {
                builder.setLuck(playerEntity.getLuck()).setParameter(LootContextParameters.THIS_ENTITY, playerEntity);
            }

            lootTable.fill(this, builder.build(C_70034155.f_44304498));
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

    @Nullable
    @Override
    public InventoryMenu m_74002254(int i, PlayerInventory playerInventory, PlayerEntity playerEntity) {
        if (this.lootTableId != null && playerEntity.isSpectator()) {
            return null;
        }

        this.generateInventoryLoot(playerInventory.player);
        return this.m_19594566(i, playerInventory);
    }

    protected abstract InventoryMenu m_19594566(int i, PlayerInventory playerInventory);
}


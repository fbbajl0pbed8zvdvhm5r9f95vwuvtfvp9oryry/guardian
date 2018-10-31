package net.minecraft.block.entity;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_70034155;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.Lootable;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootContextParameters;
import net.minecraft.world.gen.loot.LootTable;

public abstract class LootInventoryBlockEntity extends InventoryBlockEntity implements Lootable {
    protected Identifier lootTableId;
    protected long lootTableSeed;
    protected Text customName;

    protected LootInventoryBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    public static void setLootTable(BlockView blockView, Random random, BlockPos blockPos, Identifier identifier) {
        BlockEntity blockEntity = blockView.getBlockEntity(blockPos);
        if (blockEntity instanceof LootInventoryBlockEntity) {
            ((LootInventoryBlockEntity)blockEntity).setLootTable(identifier, random.nextLong());
        }
    }

    protected boolean readLootTable(NbtCompound nbtCompound) {
        if (nbtCompound.contains("LootTable", 8)) {
            this.lootTableId = new Identifier(nbtCompound.getString("LootTable"));
            this.lootTableSeed = nbtCompound.getLong("LootTableSeed");
            return true;
        } else {
            return false;
        }
    }

    protected boolean writeLootTable(NbtCompound nbtCompound) {
        if (this.lootTableId == null) {
            return false;
        }

        nbtCompound.putString("LootTable", this.lootTableId.toString());
        if (this.lootTableSeed != 0L) {
            nbtCompound.putLong("LootTableSeed", this.lootTableSeed);
        }

        return true;
    }

    public void unpackLoot(@Nullable PlayerEntity playerEntity) {
        if (this.lootTableId != null && this.world.getServer() != null) {
            LootTable lootTable = this.world.getServer().getLootTables().get(this.lootTableId);
            this.lootTableId = null;
            LootContext.Builder builder = new LootContext.Builder((ServerWorld)this.world)
                .setParameter(LootContextParameters.POSITION, new BlockPos(this.pos))
                .setOptionalRandomSeed(this.lootTableSeed);
            if (playerEntity != null) {
                builder.setLuck(playerEntity.getLuck()).setParameter(LootContextParameters.THIS_ENTITY, playerEntity);
            }

            lootTable.fill(this, builder.build(C_70034155.f_44304498));
        }
    }

    @Override
    public Identifier getLootTableId() {
        return this.lootTableId;
    }

    public void setLootTable(Identifier identifier, long l) {
        this.lootTableId = identifier;
        this.lootTableSeed = l;
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null;
    }

    public void setCustomName(@Nullable Text text) {
        this.customName = text;
    }

    @Nullable
    public Text getCustomName() {
        return this.customName;
    }

    @Override
    public ItemStack getItem(int i) {
        this.unpackLoot(null);
        return this.getInventory().get(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        this.unpackLoot(null);
        ItemStack itemStack = InventoryHelper.split(this.getInventory(), i, j);
        if (!itemStack.isEmpty()) {
            this.markDirty();
        }

        return itemStack;
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        this.unpackLoot(null);
        return InventoryHelper.remove(this.getInventory(), i);
    }

    @Override
    public void setItem(int i, @Nullable ItemStack itemStack) {
        this.unpackLoot(null);
        this.getInventory().set(i, itemStack);
        if (itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }

        this.markDirty();
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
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
        this.getInventory().clear();
    }

    protected abstract DefaultedList<ItemStack> getInventory();

    protected abstract void setInventory(DefaultedList<ItemStack> defaultedList);
}

